/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package utiljvm
import java.io.{File, IOException }, pweb.*, reflect.ClassTag

implicit class EitherDirPathAbsExts[E](thisEither: Either[E, DirPathAbs])
{ /** A [[Right]] takes a function to a [[Sequ]] of [[Either]]s. */
  def mapIterWriteResults[EE <: IOException, B <: FileWriteReport](f: DirPathAbs => Seq[Either[EE, B]])(using ClassTag[EE], ClassTag[B]):
  Either[E, FileWrittenResults[EE, B]] = thisEither.map(dir => FileWrittenResults.fromIter(dir, f(dir)))

  /** A [[Right]] takes a function to a [[Sequ]] of [[Either]]s. */
  def mapWriteResults[EE <: IOException, B <: FileWriteReport](f: DirPathAbs => Sequ[Either[EE, B]])(using ClassTag[EE], ClassTag[B]):
    Either[E, FileWrittenResults[EE, B]] = thisEither.map(dir => FileWrittenResults.fromSequ(dir, f(dir)))  
}

implicit class IOEitherDirPathAbsExts(thisEither: Either[IOExc, DirPathAbs])
{
  /** A [[Right]] takes a function to a [[Sequ]] of [[Either]]s. */
  def WriteResults[B <: FileWriteReport](f: DirPathAbs => Sequ[IOExcEither[B]])(using ClassTag[B]): IOExcEither[FileWrittenResults[IOExc, B]] =  ???// thisEither.map(dir => FileWrittenResults.fromSequ(dir, f(dir)))
}