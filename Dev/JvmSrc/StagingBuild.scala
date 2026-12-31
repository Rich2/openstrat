/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pDev
import utiljvm.*, pDoc.*, pweb.*

/** This base trait stages the HTML and CSS files for the Openstrat website, but not the JavaScript files. */
trait StagingBuild
{ /** This method stages the HTML and CSS files for the Openstrat, but not the JavaScript files. */
  def stageBase(path: DirPathAbs): Unit =
  { deb(path.writeHtml(IndexPage).reportStr)
    val cssFiles = path.writesCss(CssMain, OnlyCss)
    deb(cssFiles.reportStr)
    val docFiles: EffectReport = stageDocDir(path)
    deb(docFiles.reportStr)

    val eGameHtmlFiles: Either[IOExc, FileWrittenResults[IOExc, HtmlWriteSucc]] = path.mkSubExistOld("earthgames").mapWriteResults { egDir =>
      AppPage.eGameApps.map(page => egDir.writeHtml(page))
    }
    deb(eGameHtmlFiles.reportStr)

    val otherHtmlFiles: Either[IOExc, FileWrittenResults[IOExc, HtmlWriteSucc]] = path.mkSubExistOld("otherapps").mapWriteResults { otherDir =>
      AppPage.otherApps.map(page => otherDir.writeHtml(page))
    }
    deb(otherHtmlFiles.reportStr)

    val egridHtmlFiles: Either[IOExc, FileWrittenResults[IOExc, HtmlWriteSucc]] = path.mkSubExistOld("egrids").mapWriteResults { egridsDir =>
      AppPage.eGrids.map(page => egridsDir.writeHtml(page))
    }
    deb(egridHtmlFiles.reportStr)
  }

  def stageDocDirOld(path: DirPathAbs): Either[IOExc, FileWrittenResults[IOExc, HtmlWriteSucc]] =
  { val docPath: DirPathAbs = path / "Documentation"
    docPath.mkExistOld.mapWriteResults { res =>
      RArr(AppsPage, UtilPage, GeomPage, LessonsPage, TilingPage, EarthPage, EGridPage, DevPage, NewDevsPage, TomcatPage,
        PostgresPage, ScalaOSPage, Victoria2Page).map(file => docPath.writeHtml(file))
    }
  }

  def stageDocDir(path: DirPathAbs): EffectReport ={
    val docPath: DirPathAbs = path / "Documentation"
    val res1: DirExistsReport = docPath.mkExist
    res1.results { dir =>
      val res2: RArr[Either[IOExc, HtmlWriteSucc]] =
        RArr(AppsPage, UtilPage, GeomPage, LessonsPage, TilingPage, EarthPage, EGridPage, DevPage, NewDevsPage, TomcatPage, PostgresPage, ScalaOSPage,
        Victoria2Page).map(file => docPath.writeHtml(file))
    FileWrittenResults.fromSequ(path, res2)
    }
  }

  def stageDocumentationJs(projPath: DirPathAbs, docPath: DirPathAbs) = docPath.mkExistOld.map{ res =>
    FileWrittenResults.combine(docPath,
      jsWithMapFileRenameCopy(projPath / "out/TomcatPageJs" / "fullLinkJS.dest", docPath, "tomcat"),
      jsWithMapFileRenameCopy(projPath / "out/NewDevsPageJs" / "fullLinkJS.dest", docPath, "newdevs"),
      jsWithMapFileRenameCopy(projPath / "out/PostgresPageJs" / "fullLinkJS.dest", docPath, "postgres"),
    )
  }
}