/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pDev
import pweb.*, wcode.*, utiljvm.*, pDoc.*, java.io.IOException

/** A module for the purposes of creating POM files. */
class Module(val modName: String, fileStem: String, deps: RArr[Module])

object Module
{ /** Factory apply method for constructing a module for the purposes of creating POM files. */
  def apply(modName: String, fileStem: String, deps: Module*): Module = new Module(modName, fileStem, deps.toRArr)
}

/** Stages jars built under Mill. */
trait MillStageJars
{ /** The openstrat version of the jars you wish to stage. */
  val version: VersionPatchElem = VersionPatchElem.snap(0, 4, 2)

  /** Version of the Scala dependency. */
  val scalaVersion = VersionPatchElem(3, 10, 0)

  val pomMods1: RArr[OsModulePomVerless] = RArr(UtilPommer, GeomPommer, TilingPommer, EGridPommer, UtilJsPommer, GeomJsPommer, TilingJsPommer, GeomLetPommer, GeomFxPommer)

  val pomMods2: RArr[OsModulePomVerless] = pomMods1 +% AppsPommer

  def apply(stagingPath: DirPathAbs): Unit =
  { val res: ErrBiAcc[Throwable, FileWriteReport] = projPathFind.mapAcc { projPath =>  action(projPath, stagingPath) }
    deb(res.errsSummary)
  }

  def action(projPath: DirPathAbs, stageDirStr: DirPathAbs): ErrBiAcc[IOException, FileWriteReport]

  /** Copies a Mill built main jar from an "out" directory subdirectory to the given staging folder. */
  def millMainCopy(projPath: DirPathAbs, stageDir: DirPathAbs, moduleDir: DirPathRel, fileStemStr: String): IOExcEither[JarWriteSucc] =
    millJarCopy(projPath, stageDir, moduleDir, fileStemStr, "jar.dest", "")

  /** Copies a Mill built Javadoc jar from an "out" directory subdirectory to the given staging folder. */
  def millJavadocCopy(projPath: DirPathAbs, stageDir: DirPathAbs, moduleDir: DirPathRel, fileStemStr: String): IOExcEither[JarWriteSucc] =
    millJarCopy(projPath, stageDir, moduleDir, fileStemStr, "docJar.dest", "-javadoc")

  /** Copies a Mill built sources jar from an "out" directory subdirectory to the given staging folder. */
  def millSrcJarCopy(projPath: DirPathAbs, stageDir: DirPathAbs, moduleDir: DirPathRel, fileStemStr: String): IOExcEither[JarWriteSucc] =
    millJarCopy(projPath, stageDir, moduleDir, fileStemStr, "sourceJar.dest", "-sources")

  /** Copies a Mill built jar from an "out" directory subdirectory to the given staging directory. */
  def millJarCopy(projPath: DirPathAbs, stageDir: DirPathAbs, moduleDir: DirPathRel, fileStemStr: String, millEndDirStr: String, jarTypeStr: String):
    IOExcEither[JarWriteSucc] =
    jarFileCopy(projPath / "out" / moduleDir / millEndDirStr :-/ "out", stageDir :-/ (fileStemStr + "-" + version.str + jarTypeStr))

  /** Copies prebuilt main, Javadoc and sources jars to the libShared staging folder. */
  def jars3Copy(projPath: DirPathAbs, stageDirPath: DirPathAbs, moduleDir: DirPathRel, destStr: String): ErrBiAcc[IOException, JarWriteSucc] =
    ErrBiAcc[IOException, JarWriteSucc](
      millMainCopy(projPath,stageDirPath, moduleDir, destStr),
      millJavadocCopy(projPath, stageDirPath, moduleDir, destStr),
      millSrcJarCopy(projPath, stageDirPath, moduleDir, destStr))
}

/** Function object to stage the module all the JVM jars built under Mill. */
object MillJars extends MillStageJars
{
  def main(args: Array[String]): Unit = stagingPathDo { stagingPath => apply(stagingPath) }

  override def action(projPath: DirPathAbs, stagingRootDir: DirPathAbs): ErrBiAcc[IOException, FileWriteReport] =
  { /** Destination for single folder for JARs. */
    val sharedPath: DirPathAbs = stagingRootDir / "libShared"

    val res1: ErrBiAcc[IOException, FileWriteReport] = sharedPath.mkExistOld.mapAcc{ res1 =>
      pomMods2.mapErrBiAcc{ pm => millMainCopy(projPath, sharedPath, pm.moduleDir, pm.artifactStr)  }
    }    
    res1
  }
}

/** Function object to stage the module all the JVM jars built under Mill. */
object MillAllJars extends MillStageJars
{
  def main(args: Array[String]): Unit = stagingPathDo { stagingPath => apply(stagingPath) }

  override def action(projPath: DirPathAbs, stagingRootDir: DirPathAbs): ErrBiAcc[IOException, FileWriteReport] =
  { /** Destination for single folder for JARs. */
    val sharedPath: DirPathAbs = stagingRootDir / "libShared"

    val pomWriter = OsPomsWriter(version, scalaVersion)
    val res1: ErrBiAcc[IOException, FileWriteReport] =
      sharedPath.mkExistOld.mapAcc { res1 =>  pomMods2.flatMapErrBiAcc { pm => jars3Copy(projPath, sharedPath, pm.moduleDir, pm.artifactStr) +%
        pomWriter.stagePom(sharedPath, pm.version(version, scalaVersion)) }
      }

    val repositaryPath: DirPathAbs = stagingRootDir / "richstrat"
    val res2: ErrBiAcc[IOException, FileWriteReport] = repositaryPath.mkExistOld.mapAcc{ r1 =>
      pomMods1.flatMapErrBiAcc { pm =>
        val modulePath: DirPathAbs = repositaryPath / pm.artifactStr
        modulePath.mkExistOld
        val verPath: DirPathAbs = modulePath / version.str
        verPath.mkExistOld
        debvar(verPath)
        jars3Copy(projPath, verPath, pm.moduleDir, pm.artifactStr) +% pomWriter.stagePom(verPath, pm.version(version, scalaVersion))
      }
    }
    res1 ++ res2
  }
}