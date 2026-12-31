/* Copyright 2026 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package geom
import utiljvm.*, pweb.*, webjvm.*

@main def TestHtmlApp: Unit =
{
  projPathFind.fold(err => deb(err.toString)){(path: DirPathAbs) =>
    debvar(path)
    val targ = path / "target/GeomTest"
    path.mkExistOld
    targ.mkExistOld
    val res = targ.writeHtml(TestPage1)
    deb(res.str1Line)
  }
}