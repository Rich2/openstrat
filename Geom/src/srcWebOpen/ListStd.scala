/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pweb; package osweb

/** A rule for HTML list items of the Large List CSS class. */
object ListStdRule extends CssRule1
{ override def selector: CssPartialSelector = ListStdAtt
  override def decsArr: RArr[CssDecBase] = RArr(PadLeftDec (1.em))
}

val liStdRule: CssRule = CssRule(ListStdAtt.child(LiHtml), MarginTBDec(1.em))

/** LargeList class attribute. */
object ListStdAtt extends ClassAtt("ListStd")

/** Common trait for large ordered and unordered HTML Lists. */
trait ListStd extends HtmlTagLines
{ /** Any other attributes in addition to LargeListAtt */
  def otherAttribs: RArr[HAtt]

  override def attribs: RArr[HAtt] = ListStdAtt %: otherAttribs
}

/** An HTML OL ordered list with the LargeList CSS class */
class OlStd(val contents: RArr[XCon], val otherAttribs: RArr[XAtt]) extends OlHtml, ListStd

object OlStd
{/** Factory apply method for a large HTML OL ordered list. */
  def apply(contents: XCon*): OlStd = new OlStd(contents.toArr, RArr())

  /** Factory apply method for a large HTML OL ordered list. */
  def apply(contents: RArr[XCon], attribs: RArr[XAtt] = RArr()): OlStd = new OlStd(contents, attribs)

  /** Factory method for a large HTML OL ordered list from [[String]]s. */
  def strs(items: String*): OlStd = new OlStd(items.mapArr(LiHtml(_)), RArr())
}

/** An HTML UL unordered list with the LargeList CSS class */
class UlStd(val contents: RArr[XCon], val otherAttribs: RArr[HAtt]) extends OlHtml, ListStd

object UlStd
{/** Factory apply method for a large HTML UL unordered list. */
  def apply(contents: XCon*): UlStd = new UlStd(contents.toArr, RArr())

  /** Factory apply method for a large HTML UL unordered list. */
  def apply(contents: RArr[XCon], attribs: RArr[HAtt] = RArr()): UlStd = new UlStd(contents, attribs)

  /** Factory method for a large HTML UL unordered list from [[String]]s. */
  def strs(items: String*): UlStd = new UlStd(items.mapArr(LiHtml(_)), RArr())
}