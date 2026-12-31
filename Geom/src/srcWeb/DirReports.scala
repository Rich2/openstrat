/* Copyright 2026 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pweb

trait DirExistsReport extends EffectReport, DirPathAbs
{
  def results(f: DirExists => EffectReport): EffectReport
}

/** Directory now exists. It may have already existed or have just been created. */
trait DirExists extends DirExistsReport, ReportSucc
{ override def reportStr: String = ??? // detailStr -- reportTypeStr
  //override def detailStr: String = asStr
}

/** Confirmation that a directory existed. */
class DirFailed(val arrayUnsafe: Array[String], val exception: IOExc) extends DirExistsReport, ReportFail
{ override def reportTypeStr: String = "Directory existed"
  override def reportStr: String = "directory failed"
  override def results(f: DirExists => EffectReport): EffectReport = this
}

object DirFailed
{
  def apply(arrayUnsafe: Array[String], exception: IOExc): DirFailed = new DirFailed(arrayUnsafe, exception)

  def str(inp: String, exception: IOExc): DirFailed = new DirFailed(inp.pathArray, exception)
}

/** Confirmation that a directory existed. */
class DirExisted(val arrayUnsafe: Array[String]) extends DirExists
{ override def reportTypeStr: String = "Directory existed"
  override def results(f: DirExists => EffectReport): EffectReport = f(this)
}

object DirExisted
{
  def strs(strs: String*): DirExisted = new DirExisted(strs.toArray)

  def str(inp: String): DirExisted = new DirExisted(inp.pathArray)
}

/** Confirmation that a directory was created. */
case class DirCreated(val arrayUnsafe: Array[String]) extends DirExists
{ override def reportTypeStr: String = "Directory created"
  override def results(f: DirExists => EffectReport): EffectReport = this
}

object DirCreated
{ def strs(strs: String*): DirCreated = new DirCreated(strs.toArray)

  def str(inp: String): DirCreated = new DirCreated(inp.pathArray)
}