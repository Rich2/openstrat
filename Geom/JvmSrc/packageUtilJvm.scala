/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat
import pParse.*, pweb.*, java.io.*, java.nio.file.{ Files, Paths }

/** This package is for Java byte code targets. */
package object utiljvm
{ /** [[String]] for the user's home directory. */
  val userHomeDir: String = System.getProperty("user.home")

  val yourDir: String = userHomeDir / "AppData/Local/OpenStratData"

  /** Saves text file to specified file at given path directory. */
  def saveTextFile(path: String, fileName: String, output: String): Unit =
  { val dir: File = new File(path)
    if (!dir.exists) dir.mkdirs
    val pw = new PrintWriter(new File(path / fileName))
    pw.write(output)
    pw.close
  }
  
  def loadResourceStr(resourceName: String): IOExcEither[String] =
  { try Right(io.Source.fromResource(resourceName).mkString)    
    catch { case ioe: IOException => Left(ioe)}
  }

  /** Attempts to load text file into a [[String]]. */
  def loadTextFile(pathFileName: String): IOExcEither[String] =
  { var file1: io.BufferedSource = null
    try
    { file1 = io.Source.fromFile(pathFileName)
      val file2 = file1.getLines().mkString      
      Right(file2)
    }
    catch{ case err: java.io.IOException => Left(err) }
    finally{ if(file1 != null) file1.close }    
  }

  /** Attempts to load a value of the specified type from an RSON format file. */
  def fromRsonFileFind[A: Unshow](fileName: String): Either[IOException | ParseException, A] = loadTextFile(fileName).findType[A]

  /** Attempts to load a value of the specified type from an RSON format file, in case of failure returns the else default value. */
  def fromRsonFileFindElse[A: Unshow](fileName: String, elseValue: => A): A = fromRsonFileFind(fileName).getOrElse(elseValue)

  /** Attempts to find and load file, attempts to parse the file, attempts to find object of type A. If all stages successful, calls procedure (Unit returning
   * function) with that object of type A */
  def fromRsonFileFindForeach[A: Unshow](fileName: String, f: A => Unit): Unit = fromRsonFileFind(fileName).foreach(f)

  /** Attempts to load the value of a setting of the specified name from a file. */
  def settFromFile[A: Unshow](settingStr: String, fileName: String): ExcEither[A] = loadTextFile(fileName).findSetting[A](settingStr)
  
  /** Attempts tp load file and then parse the file asa String into RSON [[Statement]]s. */
  def StatementsFromFile(fileName: String): ExcEither[RArr[Statement]] = loadTextFile(fileName).flatMap(_.parseStatements)

  /** Attempts to load the value of a setting of the specified name from a file, in case of failure returns the else default value. */
  def settFromFileElse[A: Unshow](settingStr: String, fileName: String, elseValue: A): A = settFromFile[A](settingStr, fileName).getOrElse(elseValue)

  /** Writes the String given in the second parameter to the full path and filename given by the first name. Returns a successful message on success. */
  def pathStrWriteStr(pathName: String, content: String): IOExcEither[FileWriteReport] =
  { var oErr: Option[IOExc] = None
    var opw: Option[FileWriter] = None
    try
    { opw = Some(new FileWriter(new File(pathName)))
      opw.get.write(content)
    }

    catch { case e: IOExc => oErr = Some(e) }
    finally { opw.foreach(_.close()) }
    oErr.fld(Right(FileWriteSucc.pathStr(pathName)), FailIO(_))
  }
  
  //def RsonWriteFile(pathName: String, content: String): IOExcEither[RsonFileWritten] = pathStrWriteStr(pathName, content).map(fw => RsonFileWritten(pathName))

  /** Copies file from the full path-name of the first parameter to the full path-name of the second parameter. */
  def copyFilebyStrs(fromStr:  String, toStr: String): IOExcEither[FileWriteReport] =
  { import java.nio.file.*
    var oErr: Option[IOExc] = None
    try{ Files.copy(Paths.get(fromStr), Paths.get(toStr), StandardCopyOption.REPLACE_EXISTING) }
    catch { case e: IOExc => oErr = Some(e) }
    oErr.fld(Right(FileWriteSucc.pathStr(toStr)), FailIO(_))
  }  

  /** Write a [[String]] to a file in the subdirectory of the home directory. */
  def homeWrite(dir: String, fileName: String, str: String): IOExcEither[FileWriteReport] =
  { val h: String = System.getProperty("user.home")
    pathStrWriteStr(h / dir / fileName, str)
  }

  /** Function object apply method to get statements from a Java build resource. */
  def statementsFromResource(fileName: String): ExcEither[RArr[Statement]] =
    loadResourceStr(fileName).map(_.toArray).flatMap(srcToEStatements(_, fileName))

  /** Function object apply method to get FileStatements from a Java build resource. */
  def fileStatementsFromResource(fileName: String): ExcEither[FileStatements] = statementsFromResource(fileName).map(FileStatements(_))

  /** The current GMT time as a [[String]] in RFC_1123_DATE_TIME. */
  def gmtNowStr: String =
  { import java.time.*, java.time.format.*
    val time: ZonedDateTime = Instant.now().atZone(ZoneId.of("GMT"))
    time.format(DateTimeFormatter.RFC_1123_DATE_TIME)
  }
}