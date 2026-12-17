/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pDev
import utiljvm.*, pweb.*

trait DevHtmls
{ def jsPathStr(path: DirPathAbs, outerModuleName: String, isFast: Boolean, name: String): String
  def scalaVersionStr = "3.10.0"
  def toolStr: String
  def appOuterModuleName: String
  def appNames = StrArr("Diceless", "Discov", "IndRev", "Sors", "WW1", "WW2", "BC305", "Zug", "Dungeon", "Planets", "Chess")
  def egridNames = StrArr("EG1300", "EG1000", "EG640", "EG460", "EG320")

  def main(args: Array[String]): Unit =
  {
    projPathDo { path0 =>
      args.length match
      { case 0 => deb("No args, no files created.")
        case _ if args(0) == "all" => appNames.foreach { name => writeFastFull(path0, appOuterModuleName, name) }
        case _ => args.filter(arg => appNames.exists(_ == arg)).foreach(arg => writeFastFull(path0, "EGridJs", arg))
      }
    }
  }

  def writeFastFull(path: DirPathAbs, outerModuleName: String, name: String): FileWrittenResults[IOExc, HtmlWriteSucc] =
  { val fastPage: HtmlPage = makeFile(path, outerModuleName, true, name)
    val path2: DirPathAbs = path / "Dev/target/DevPages"
    //val path2: DirPathAbs = path.mkSubExist("Dev/target/DevPages")
    val fl1: Either[IOExc, HtmlWriteSucc] = path.writeHtml(s"$name${toolStr}Fast.html", fastPage)
    val fullPage = makeFile(path, outerModuleName, false, name)
    val fl2 = path.writeHtml(s"$name${toolStr}Full,html", fullPage)
    FileWrittenResults(path2, fl1, fl2)
  }

  def makeFile(path: DirPathAbs, outerModuleName: String, isFast: Boolean, name: String): HtmlPage =
  {
    def jsPathStr2 = jsPathStr(path, outerModuleName, isFast, name).enquote

    val noCacheScript = s""" // aid local development in ensuring script not cached during a simple refresh
    |  var script = document.createElement("script");
    |  script.setAttribute("type", "text/javascript");
    |  script.setAttribute("src", ${jsPathStr2}+Date.now().toString());
    |  document.getElementsByTagName("head")[0].appendChild(script);
    |  script.addEventListener('load', function(e) { ${name}AppJs.main(); });""".stripMargin

    val style = StyleHtml(BodyRule(MarginDec(0.px), DecOverflowHidden))
    val head = HeadHtml.title("OpenStrat:" -- name, HtmlNoCache, style)
    val script = ScriptHtml.inlineJsStr(noCacheScript)
    val body = BodyHtml(CanvasHtml.id("scanv"), NoScriptHtml(), script)
    HtmlPage(head, body)
  }
}

object DevSbtHtmls extends DevHtmls
{ override val toolStr: String = "Sbt"
  override val appOuterModuleName: String = "AppsJs"

  override def jsPathStr(path: DirPathAbs, outerModuleName: String, isFast: Boolean, name: String): String =
  { val jsStr = ife(isFast, "fast", "")
    "../../../Apps/AppsJs/target/scala-$scalaVersionStr/appsjs-${name}-${jsStr}opt/main.js?"
  }
}

object DevMillHtmls extends DevHtmls
{ override val toolStr: String = "Mill"
  override val appOuterModuleName: String = "AppJs"
  override def jsPathStr(path: DirPathAbs, outerModuleName: String, isFast: Boolean, name: String): String =
  { val jsStr = ife(isFast, "fast", "full")
    s"../../../out/$outerModuleName/$name/${jsStr}Opt.dest/out.js?"
  }
}