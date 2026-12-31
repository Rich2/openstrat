/* Copyright 2026 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat; package pweb
import java.io.IOException, annotation.unchecked.uncheckedVariance, reflect.ClassTag, collection.mutable.ArrayBuffer 

/** Report of successful file write. */
trait FileWriteReport extends EffectReport
{ def arrayUnsafe: Array[String]

  def fileTypeStr: String

  def classStr: String
  def filePath: FilePathAbs = new FilePathAbs(arrayUnsafe)

  final def filePathStr: String = filePath.asStr
  final def fileNameStr: String = arrayUnsafe.last
  final def dirPathStr: String = filePath.dirPathStr  
  final override def reportTypeStr: String = fileTypeStr -- "written"
  final override def toString: String = classStr + filePathStr.enParenth
  final override def reportStr: String = s"$fileNameStr written to $dirPathStr"
}

object FileWriteReport
{
  
}

trait FileWriteSucc extends FileWriteReport, ReportSucc

object FileWriteSucc
{
  /** Factory apply method to construct [[FileWriteReport]] report. */
  def apply(dirPath: DirPathAbs): FileWriteReport = FileWrittenGen(dirPath.arrayUnsafe)

  /** Factory apply method to construct [[FileWriteReport]] report. */
  def pathStr(dirStr: String): FileWriteReport = new FileWrittenGen(dirStr.pathArray)

  //  given namedTypeEv: ShowType[FileWritten] = new ShowFileWrittenGen[FileWritten]

  /*given resultsBuilderEv[E <: IOException, A <: FileWritten](using ctE: ClassTag[E], ctA: ClassTag[A]): ResultsBuilder[E, A, FileWrittenResults[E, A]] =
    new ResultsBuilder[E, A, FileWrittenResults[E, A]]
    { override def fromArrays(arrayE: Array[E], arrayA: Array[A], arrayR: Array[FileWrittenResults[E, A]]): FileWrittenResults[E, A] =
      FileWrittenResults.fromArrays(arrayE, arrayA, arrayR)
    }*/

  /** Report of successful file write. */
  case class FileWrittenGen(val arrayUnsafe: Array[String]) extends FileWriteReport, FileWriteSucc{
    override def fileTypeStr: String = "file"

    override def classStr: String = "FileWrittenGen"
  }
}

trait FileWriteFail extends FileWriteReport, ReportFail

trait FileWriteFailBuilder[+A <: FileWriteReport]
{
  def apply(filePath: FilePathAbs, err: IOExc): A & FileWriteFail
}

/** Trait for grouping the results of file writing attempts. */
trait FileWrittenResults[+E <: IOException, +A <: FileWriteReport] extends Results[E, A]
{ def optArray: Option[Array[String]]
  def optPath: Option[DirPathAbs] = optArray.map(array => DirPathAbs.fromArray(array))
  override def subs: RArr[FileWrittenResults[E, A]] @uncheckedVariance
  def destStr = optPath match
  { case Some(path) => path.asStr
    case None => "various locations"
  }
  override def reportStr: String = s"$numSuccs files, $numFails fails written to $destStr."
}

object FileWrittenResults
{ 
  def apply[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, eithers: Either[E, A]*)(using ClassTag[E], ClassTag[A]): FileWrittenResults[E, A] =
    fromIter(dirPath, eithers)

  def errs[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, errs: E*)(using ctE: ClassTag[E], ctA: ClassTag[A]): FileWrittenResults[E, A] =
    new FileWrittenResultsGen[E, A](errs.toArray, Array(), Array(), Some(dirPath.arrayUnsafe))
  
  def errArray[E <: IOException, A <: FileWriteReport](failsArray: Array[E], dirPath: DirPathAbs)(using ctE: ClassTag[E], ctA: ClassTag[A]): FileWrittenResults[E, A] =
    new FileWrittenResultsGen[E, A](failsArray, Array(), Array(), Some(dirPath.arrayUnsafe))
  
  /** Constructs [[FileWrittenResults]] from 3 [[Array]]s. */
  def fromArrays[E <: IOException, A <: FileWriteReport](failsArr: Array[E], succsArr: Array[A], subsArr: Array[FileWrittenResults[E, A]], dirPath: DirPathAbs ):
  FileWrittenResults[E, A] = FileWrittenResultsGen(failsArr, succsArr, subsArr, Some(dirPath.arrayUnsafe))

  /** Constructs [[FileWrittenResults]] from 3 [[Array]]s. */
  def fromArrays[E <: IOException, A <: FileWriteReport](failsArr: Array[E], succsArr: Array[A], subsArr: Array[FileWrittenResults[E, A]]):
  FileWrittenResults[E, A] = FileWrittenResultsGen(failsArr, succsArr, subsArr, None)

  def fromSequ[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, input: Sequ[Either[E, A]])(using ClassTag[E], ClassTag[A]): FileWrittenResults[E, A] ={
    val eBuff = new ArrayBuffer[E]()
    val aBuff = new ArrayBuffer[A]()
    input.foreach {
      case Left(err) => eBuff.append(err)
      case Right(rep) => aBuff.append(rep)
    }
    new FileWrittenResultsGen[E, A](eBuff.toArray, aBuff.toArray, Array(), Some(dirPath.arrayUnsafe))
  }
  
  def fromIter[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, input: Iterable[Either[E, A]])(using ClassTag[E], ClassTag[A]):
    FileWrittenResults[E, A] =
  { val eBuff = new ArrayBuffer[E]()
    val aBuff = new ArrayBuffer[A]()
    input.foreach {
      case Left(err) => eBuff.append(err)
      case Right(rep) => aBuff.append(rep)      
    }
    new FileWrittenResultsGen[E, A](eBuff.toArray, aBuff.toArray, Array(), Some(dirPath.arrayUnsafe))
  }

  def combine[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, input: FileWrittenResults[E, A]*)(using ctE: ClassTag[E], ctA: ClassTag[A]):
    FileWrittenResults[E, A] =
  { val eBuff: ArrayBuffer[E] = new ArrayBuffer[E]()
    val aBuff: ArrayBuffer[A] = new ArrayBuffer[A]()
    val rBuff: ArrayBuffer[FileWrittenResults[E, A]] = new ArrayBuffer[FileWrittenResults[E, A]]()
    input.foreach { res =>
      res.fails.foreach(eBuff.append(_))
      res.succs.foreach(aBuff.append(_))
      res.subs.foreach((sub: FileWrittenResults[E, A]) => rBuff.append(sub))
    }
    FileWrittenResults.fromArrays(eBuff.toArray, aBuff.toArray, rBuff.toArray, dirPath)
  }

  def combine[E <: IOException, A <: FileWriteReport](dirPath: DirPathAbs, input: RArr[FileWrittenResults[E, A]])(using ctE: ClassTag[E], ctA: ClassTag[A]): FileWrittenResults[E, A] ={
    val eBuff: ArrayBuffer[E] = new ArrayBuffer[E]()
    val jBuff: ArrayBuffer[A] = new ArrayBuffer[A]()
    val rBuff: ArrayBuffer[FileWrittenResults[E, A]] = new ArrayBuffer[FileWrittenResults[E, A]]()
    input.foreach { res =>
      res.fails.foreach(eBuff.append(_))
      res.succs.foreach(jBuff.append(_))
      res.subs.foreach((sub: FileWrittenResults[E, A]) => rBuff.append(sub))
    }
    FileWrittenResults.fromArrays(eBuff.toArray, jBuff.toArray, rBuff.toArray, dirPath)
  }


  /** Implementation class for the general case of [[FileWrittenResults]]. */
  class FileWrittenResultsGen[+E <: IOException, +A <: FileWriteReport](val failsArray: Array[E] @uncheckedVariance, val succsArray: Array[A] @uncheckedVariance,
    val subsArr: Array[FileWrittenResults[E, A] @uncheckedVariance], val optArray: Option[Array[String]]) extends FileWrittenResults[E, A]
  { override def subs: RArr[FileWrittenResults[E, A]] = new RArr(subsArr)
    override def reportTypeStr: String = "FileWriteResults"
  }
}

/*abstract class FileWrittenResultsBuilder[E <: IOException, A <: FileWritten, R <: FileWrittenResults[E, A]](using classTagE: ClassTag[E],
  classTagA: ClassTag[A], classTagR: ClassTag[R]) extends ResultsBuilder[E, A, R]
{ /** Constructs the given [[Results]] class from an [[Array]] of errors and an [[Array]] of successes. */
  def fromStrArrays(dirStr: String, arrayE: Array[E], arrayA: Array[A], arrayR: Array[R]): R
  
  /** Constructs the given [[Results]] class from a [[Sequ]] of [[Either]]s. */
  def fromSequ(dirStr: String, seq: Sequ[Either[E, A]]): R =
  { val eBuff: ArrayBuffer[E] = new ArrayBuffer[E]()
    val aBuff: ArrayBuffer[A] = new ArrayBuffer[A]()
    seq.foreach(_.fold(eBuff.append(_), aBuff.append(_)))
    fromStrArrays(dirStr, eBuff.toArray, aBuff.toArray, Array[R]())
  }
}*/

trait TxtWriteReport extends FileWriteReport

/** Report of successful text file write. */
class TxtWriteSucc(val arrayUnsafe: Array[String]) extends TxtWriteReport, FileWriteSucc
{ override def fileTypeStr: String = "text"
  override def classStr: String = "TextFileWritten"
}

object TxtWriteSucc
{ /** Factory apply method to construct [[TxtWriteSucc]] report. */
  def apply(filePath: FilePathAbs): TxtWriteSucc = new TxtWriteSucc(filePath.arrayUnsafe)

  /** Implicit evidence / instance of [[ShowType]] for [[TxtWriteSucc]] */
  given namedTypeEv: ShowType[TxtWriteSucc] = new ShowFileWritten[TxtWriteSucc]
  { override val filePrefix: String = "Text"
    override def typeStr: String = "TextFileWritten"
  }
}

/** Report of successful RSON file write. */
class RsonFileWritten(val arrayUnsafe: Array[String]) extends FileWriteReport
{ override def fileTypeStr: String = "RSON"
  override def classStr: String = "RsonFileWritten"
}

object RsonFileWritten
{ /** Factory apply method to construct [[RsonFileWritten]] report. */
  def apply(filePath: FilePathAbs): RsonFileWritten = new RsonFileWritten(filePath.arrayUnsafe)

  /** Implicit evidence / instance of [[ShowType]] for [[RsonFileWritten]] */
  given namedTypeEv: ShowType[RsonFileWritten] = new ShowFileWritten[RsonFileWritten]
  { override val filePrefix: String = "RSON"
    override def typeStr: String = "RsonFileWritten"
  }
}

/** [[Show]] type class instances for file writing reports. Their main purpose is not to [[Persist]] [[ShowFileWritten]]s but to be able to accumulate and
 * summarise them. */
trait ShowFileWritten[A <: FileWriteReport] extends ShowEffectReport[A]
{ /** The file prefix such as HTML, Js or CSS. */
  def filePrefix: String

  override def typeStr: String = "FileWritten"
  override def strT(obj: A): String = typeStr

  override def actionStr(numSuccesses: Int): String =
  { val filePrefix2 = ife(filePrefix == "", "", filePrefix + " ")
    val fw: String = ife(numSuccesses == 1, "file", "files")
    s"$filePrefix2$fw written successfully"
  }
}