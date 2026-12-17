/* Copyright 2026 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pweb
import java.io.IOException, annotation.unchecked.uncheckedVariance

/** Report of HTML file write attempt. */
trait HtmlWriteReport extends FileWriteReport
{
  override def fileTypeStr: String = "HTML"
}

object HtmlWriteReport
{
  given failEv: FileWriteFailBuilder[HtmlWriteReport] = new FileWriteFailBuilder[HtmlWriteReport]
  {
    override def apply(filePath: FilePathAbs, err: IOExc): HtmlWriteFail = HtmlWriteFail(filePath, err)
  }
}

/** Report of successful HTML file write. */
class HtmlWriteSucc(val arrayUnsafe: Array[String]) extends HtmlWriteReport, FileWriteSucc
{ override def classStr: String = "HtmlWriteSucc"
}

object HtmlWriteSucc
{ /** Factory apply method to construct [[HtmlWriteSucc]] report. */
  def apply(filePath: FilePathAbs): HtmlWriteSucc = new HtmlWriteSucc(filePath.arrayUnsafe)
  
  /** Implicit evidence / instance of [[ShowType]] for [[HtmlWriteSucc]] */
  given namedTypeEv: ShowType[HtmlWriteSucc] = new ShowFileWritten[HtmlWriteSucc]
  { override val filePrefix: String = "HTML"
    override def typeStr: String = "HtmlFileWritten"
  }  
}

class HtmlWriteFail(val arrayUnsafe: Array[String], val err: IOExc) extends HtmlWriteReport, FileWriteFail
{ override def classStr: String = "HtmlWriteFail"
}

object HtmlWriteFail{
  /** Factory apply method to construct [[HtmlWriteSucc]] report. */
  def apply(filePath: FilePathAbs, err: IOExc): HtmlWriteFail = new HtmlWriteFail(filePath.arrayUnsafe, err)
}

/** Report of CSS file write attempt. */
trait CssWriteReport extends FileWriteReport

/** Report of successful CSS file write. */
class CssWriteSucc(val arrayUnsafe: Array[String]) extends CssWriteReport, FileWriteSucc
{ override def fileTypeStr: String = "CSS"
  override def classStr: String = "CssWritten"
}

object CssWriteSucc
{ /** Factory apply method to construct [[CssWriteSucc]] report. */
  def apply(filePath: FilePathAbs): CssWriteSucc = new CssWriteSucc(filePath.arrayUnsafe)

  /** Implicit evidence / instance of [[ShowType]] for [[CssWriteSucc]] */
  given showTypeEv: ShowType[CssWriteSucc] = new ShowFileWritten[CssWriteSucc]
  { override val filePrefix: String = "CSS"
    override def typeStr: String = "CssFileWritten"
  }
}

/** Report of Jar file write attempt. */
trait JarWriteReport extends FileWriteReport

/** Report of successful Jar file write. */
class JarWriteSucc(val arrayUnsafe: Array[String]) extends JarWriteReport, FileWriteSucc
{ override def fileTypeStr: String = "JAR"
  override def classStr: String = "JarWritten"
}

object JarWriteSucc
{ /** Factory apply method to construct [[JarWriteSucc]] report. */
  def apply(filePath: FilePathAbs): JarWriteSucc = new JarWriteSucc(filePath.arrayUnsafe)

  /** Implicit evidence / instance of [[ShowType]] for [[JarWriteSucc]] */
  given showTypeEv: ShowType[JarWriteSucc] = new ShowFileWritten[JarWriteSucc]
  { override val filePrefix: String = "Jar"
    override def typeStr: String = "JarFileWritten"
  }
}

/** Report of POM file write attempt. */
trait PomWriteReport extends FileWriteReport

/** Report of successful POM file write. */
class PomWriteSucc(val arrayUnsafe: Array[String]) extends PomWriteReport, FileWriteSucc
{ override def fileTypeStr: String = "POM"
  override def classStr: String = "PomFileWritten"
}

object PomWriteSucc
{ /** Factory apply method to construct [[PomWriteSucc]] report. */
  def apply(filePath: FilePathAbs): PomWriteSucc = new PomWriteSucc(filePath.arrayUnsafe)

  given namedTypeEv: ShowType[PomWriteSucc] = new ShowFileWritten[PomWriteSucc]
  { override val filePrefix: String = "POM"
    override def typeStr: String = "PomFileWritten"
  }
}