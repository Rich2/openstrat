/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package utiljvm
import java.io.{File, IOException }, pweb.*, reflect.ClassTag

implicit class EitherDirPathAbsExts[E](thisEither: Either[E, DirPathAbs])
{ /** A [[Right]] takes a function to a [[Sequ]] of [[Either]]s. */
  def mapIterWriteResults[EE <: IOException, B <: FileWritten](f: DirPathAbs => Seq[Either[EE, B]])(using ClassTag[EE], ClassTag[B]):
  Either[E, FileWrittenResults[EE, B]] = thisEither.map(dir => FileWrittenResults.fromIter(dir, f(dir)))

  /** A [[Right]] takes a function to a [[Sequ]] of [[Either]]s. */
  def mapWriteResults[EE <: IOException, B <: FileWritten](f: DirPathAbs => Sequ[Either[EE, B]])(using ClassTag[EE], ClassTag[B]):
    Either[E, FileWrittenResults[EE, B]] = thisEither.map(dir => FileWrittenResults.fromSequ(dir, f(dir)))  
}