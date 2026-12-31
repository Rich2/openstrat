/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package utiljvm
import pweb.*

trait ServletUtil
{
  def name: String
  def procArgs(args: Array[String]): Unit =
  {
    args.length match
    { case 0 => deb("No args")      
      case _ => dirs(DirPathAbs(args(0)))
    }
  }

  def dirs(dirPath: DirPathAbs): Unit =
  {
    dirPath.doIfDirExists{path =>
      val topPath = dirPath / name
      topPath.mkExistOld
      val wiPath = topPath / "WEB-INF"
      wiPath.mkExistOld
      val classesPath = wiPath / "classes"
      classesPath.mkExistOld
      val libPath = wiPath / "lib"
      libPath.mkExistOld
    }
    deb("directory path =" -- dirPath.asStr)
  }
}