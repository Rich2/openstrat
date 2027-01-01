/* Copyright 2018-26 Richard Oliver. Licensed under Apache Licence version 2.0. */
package ostrat
import annotation.unchecked.uncheckedVariance, reflect.ClassTag

/** This the base trait for all efficient sequence collections based on Array like classes, Arrays, ArrayBuffers etc. The final classes compile time wrap the
 * platform Array and buffer classes. So currently there are just two classes for each type A, An ArrImut that wraps a standard immutable Array to produce an
 * immutable array, and a ArrBuff that wraps an ArrayBuffer. Currently, this just in a standard ArrayBuffer. Where A is a compound value types or an AnyVal
 * type. Note there is no generalised sumBy[B](f: A => B): B, method included, as it is more runtime efficient to include this as an extension method in the
 * B companion object of the user created types. */
trait Sequ[+A] extends Any, SeqLikeBacked[A @uncheckedVariance]
{ /** The final type of this object. */
  type ThisT <: Sequ[A]

  /** The length of this Sequence. This will have the same value as the dataLength property inherited from [[SeqLike]][A]. */
  def length: Int

  /** Just a handy shortcut to give the length of this collection as a string. */
  def lenStr: String = length.toString

  /** Method for keeping the typer happy when returning this as an instance of ThisT. */
  @inline def returnThis: ThisT = this.asInstanceOf[ThisT]

  /** Accesses the defining sequence element by a 0 based index. */
  @inline def apply(index: Int): A

  /** like the apply method accesses the defining sequence element by a 0 based index, but cycles around for indexes less that 0 and equal or greater than index
   * length. */
  def indexCycle(index: Int): A = apply(index %% length)

  /** The first element of this sequence. */
  @inline def head: A = apply(0)

  /** Returns the [[Some]] of the first element unless the sequence is empty in which case it returns [[None]]. */
  def headOption: Option[A] = ife(length > 0, Some(apply(0)), None)

  /** The last element of this sequence. */
  @inline def last: A = apply(length - 1)

  /** Returns the [[Some]] of the last element unless the sequence is empty in which case it returns [[None]]. */
  def lastOption: Option[A] = ife(length > 0, Some(last), None)

  /** Is this sequence empty? */
  @inline def empty: Boolean = length <= 0

  /** Is this sequence non-empty? */
  @inline def nonEmpty: Boolean = length > 0

  /** Returns the head element unless this [[Sequ]] is empty, in which case it returns the elseValue. */
  def headElse(elseValue: => A @uncheckedVariance): A = ife(length > 0, apply(0), elseValue)

  /** Returns the last element unless this [[Sequ]] is empty, in which case it returns the elseValue. */
  def lastElse(elseValue: => A @uncheckedVariance): A = ife(length > 0, apply(length - 1), elseValue)

  /** Folds over the non-existence / existence of a head element. The first parameter is a value for an empty sequence, the second parameter passed as a
   * separate parameter list is a function on the head element. */
  def headFold[B](noHead: => B)(ifHead: A => B): B = ife(length >= 1, ifHead(head), noHead)

  /** Folds over the non-existence / existence of a head element. If the sequence is nonEmpty applies toString to head element else returns the noHead parameter
   * string. */
  def headFoldToString[B](noHead: => String): String = ife(length >= 1, apply(0).toString, noHead)

  /** Folds over the non-existence / existence of a last element. The first parameter is a value for an empty sequence, the second parameter passed as a
   * separate parameter list is a function on the last element. */
  def lastFold[B](noLast: => B)(ifLast: A => B): B = ife(length >= 1, ifLast(last), noLast)

  /** if this [[Sequ]] is nonEmpty performs the side effecting function on the head. If empty procedure is applied. */
  def ifHead[U](f: A => U): Unit = if(length >= 1) f(apply(0))

  /** Applies an index to this ArrayLike collection which cycles back to element 0, when it reaches the end of the collection. Accepts even negative integers as
   * an index value without throwing an exception. */
  @inline def cycleGet(index: Int): A = apply(index %% length)

  /** Performs a side effecting function on each element of this sequence in order. The function may return Unit. If it does return a non-Unit value it is
   * discarded. The [U] type parameter is there just to avoid warnings about discarded values and can be ignored by method users. */
  def foreach[U](f: A => U): Unit =
  { var count = 0
    while(count < length)
    { f(apply(count))
      count = count + 1
    }
  }

  /** Index with foreach. Performs a side effecting function on the index and each element of this sequence. It takes a function as a parameter. The function
   * may return Unit. If it does return a non-Unit value it is discarded. The [U] type parameter is there just to avoid warnings about discarded values and can
   * be ignored by method users. The method has 2 versions / name overloads. The default start for the index is 0 if just the function parameter is passed. The
   * second version name overload takes an [[Int]] for the first parameter list, to set the start value of the index. Note the function signature follows the
   * foreach based convention of putting the collection element 2nd or last as seen for example in fold methods' (accumulator, element) => B signature. */
  def iForeach[U](f: (Int, A) => U): Unit =
  { var count = 0
    while(count < length )
    { f(count, apply(count))
      count+= 1
    }
  }

  /** Index with foreach. Performs a side effecting function on the index and each element of this sequence. It takes a function as a parameter. The function
   * may return Unit. If it does return a non-Unit value it is discarded. The [U] type parameter is there just to avoid warnings about discarded values and can
   * be ignored by method users. The method has 2 versions / name overloads. The default start for the index is 0 if just the function parameter is passed. The
   * second version name overload takes an [[Int]] for the first parameter list, to set the start value of the index. Note the function signature follows the
   * foreach based convention of putting the collection element 2nd or last as seen for example in fold methods' (accumulator, element) => B signature. */
  def iForeach[U](startIndex: Int)(f: (Int, A) => U): Unit =
  { var count = 0
    var i: Int = startIndex
    while(count < length )
    { f(i, apply(count))
      count+= 1
      i += 1
    }
  }

  /** Specialised map to an immutable [[Arr]] of B. Applies the supplied function to every element of this sequence. */
  def map[B, ArrB <: Arr[B]](f: A => B)(using build: BuilderArrMap[B, ArrB]): ArrB =
  { val res = build.uninitialised(length)
    iForeach{ (i, a) => build.indexSet(res, i, f(a)) }
    res
  }

  /** Map to an immutable [[RArr]] of B. Applies the supplied function to every element of this sequence. */
  def mapRef[B](f: A => B)(using ct: ClassTag[B]): RArr[B] =
  { val array = new Array[B](length)
    iForeach{ (i, a) => array(i) = f(a) }
    new RArr[B](array)
  }

  /** Specialised map to an immutable [[Arr]] of B. But takes 2 functions. Applies the first supplied function to every element of the init of this sequence and
   * the second is applied to the last element if there is one. */
  def initLastMap[B, ArrB <: Arr[B]](fInit: A => B)(fLast: A => B)(using build: BuilderArrMap[B, ArrB]): ArrB =
  { val res = build.uninitialised(length)
    iUntilForeach(length - 1){ i => build.indexSet(res, i, fInit(apply(i))) }
    if (length > 0) build.indexSet(res, length - 1, fLast(apply(length - 1)))
    res
  }

  /** Takes a map function from A to Option[B] but only returns the [[Arr]] of B if all the elements map to a [[Some]]. Hence, the ArrB if returned will be the
   * same length as this sequence. */
  def optAllMap[B, ArrB <: Arr[B]](f: A => Option[B])(using build: BuilderArrMap[B, ArrB]): Option[ArrB] =
  { val res = build.uninitialised(length)
    var good = true
    var i = 0
    while(i < length & good) f(apply(i)) match
    { case Some(b) => { build.indexSet(res, i, b); i += 1 }
      case None => good = false
    }
    ife(good, Some(res), None)
  }

  /** Specialised opt map to an immutable [[Arr]] of B. Applies the supplied function to every element of this sequence. */
  def optMap[B, ArrB <: Arr[B]](f: A => Option[B])(using build: BuilderArrMap[B, ArrB]): ArrB =
  { val buff = build.newBuff()
    foreach(a => f(a).foreach(b => buff.grow(b)))
    build.buffToSeqLike(buff)
  }

  /** A map operation where the return type of the [[SeqLike]] is explicitly given by the second type parameter. */
  def mapTo[B, BB <: SeqLikeBacked[B]](build: BuilderSeqLikeMap[B, BB])(f: A => B): BB =
  { val res = build.uninitialised(length)
    var i = 0
    foreach{ el => res.setElemUnsafe(i, f(el)); i += 1 }
    res
  }

  /** Performs a side effecting function on each element of the range of index values for this sequence in order. The function may return Unit. If it does
   * return a non-Unit value it is discarded. The [U] type parameter is there just to avoid warnings about discarded values and can be ignored by method
   * users. */
  def indexToForeach[U](iFrom: Int, iTo: Int, iStep: Int = 1)(f: A => U): Unit =
  { if (iTo != iFrom & iStep == 0) throw excep("Loop step can not be 0.")
    var i: Int = iFrom
    if (iStep > 0) while (i <= iTo) {
      f(apply(i)); i += iStep
    }
    else while (i >= iTo)
    { f(apply(i))
      i += iStep
    }
  }

  /** A map operation on the range of indexed values, where the return type of the [[SeqLike]] is explicitly given by the first parameter. */
  def indexMapTo[B, BB <: SeqLikeBacked[B]](iFrom: Int, iTo: Int, iStep: Int = 1)(f: A => B)(using build: BuilderSeqLikeMap[B, BB]): BB =
  { val res = build.uninitialised(length)
    var ti = 0
    indexToForeach(iFrom, iTo, iStep) { el => res.setElemUnsafe(ti, f(el)); ti += 1 }
    res
  }

  /** Specialised map to an immutable [[ArrPairFinalA1]] of B. Applies the supplied function to every element of this sequence. */
  def mapPair[B1, ArrB1 <: Arr[B1], B2, B <: PairFinalA1Elem[B1, B2], ArrB <: ArrPairFinalA1[B1, ArrB1, B2, B]](f1: A => B1)(f2: A => B2)(using
    build: BuilderMapArrPair[B1, ArrB1, B2, B, ArrB]): ArrB =
  { val b1Res = map(f1)(using build.b1ArrBuilder)
    val b2Array = mapArray(f2)(using build.b2ClassTag)
    build.arrFromArrAndArray(b1Res, b2Array)
  }

  /** Index with element map. Applies the parameter function to the index and each respective element of this sequence. The function returns an element of type
   * B and the method as a whole returns the specialised [[Arr]] of type B. The method has 2 versions / name overloads. The default start for the index is 0 if
   * just the function parameter is passed. The second version name overload takes an [[Int]] for the first parameter list, to set the start value of the index.
   * Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen for example in fold methods
   * ' (accumulator, element) => B signature. This method should be overridden in subclasses. */
  def iMap[B, ArrB <: Arr[B]](f: (Int, A) => B)(using ev: BuilderArrMap[B, ArrB]): ArrB =
  { val res = ev.uninitialised(length)
    iForeach((i, a) => ev.indexSet(res, i, f(i, a)))
    res
  }

  /** Index with element map. Applies the parameter function to the index and each respective element of this sequence. The function returns an element of type
   * B and the method as a whole returns the specialised [[Arr]] of type B. The method has 2 versions / name overloads. The default start for the index is 0 if
   * just the function parameter is passed. The second version name overload takes an [[Int]] for the first parameter list, to set the start value of the index.
   * Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen for example in fold methods'
   * (accumulator, element) => B signature. Ideally this method should be overridden in subclasses. */
  def iMap[B, ArrB <: Arr[B]](startindex: Int)(f: (Int, A) => B)(using ev: BuilderArrMap[B, ArrB]): ArrB =
  { val res = ev.uninitialised(length)
    iForeach(startindex)((i, a) => ev.indexSet(res, i, f(i, a)))
    res
  }

  /** Specialised flatMap to a [[Arr]]. */
  def flatMap[ArrB <: Arr[?]](f: A => ArrB)(using ev: BuilderArrFlat[ArrB]): ArrB =
  { val buff: ev.BuffT = ev.newBuff()
    foreach{ a =>
      val newVals = f(a)
      ev.buffGrowArr(buff, newVals)
    }
    ev.buffToSeqLike(buff)
  }

  /** Index with element flatMap. Applies the parameter function to the index and each respective element of this sequence. The function returns a [[Arr]] of
   * elements of type B and the method as a whole flattens and then returns the specialised [[Arr]] of type B. The method has 2 versions / name overloads. The
   * default start for the index is 0 if just the function parameter is passed. The second version name overload takes an [[Int]] for the first parameter list,
   * to set the start value of the index. Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen
   * for example in fold methods' (accumulator, element) => B signature. Ideally this method should be overridden in subclasses. */
  def iFlatMap[ArrB <: Arr[?]](f: (Int, A) => ArrB)(using build: BuilderArrFlat[ArrB]): ArrB =
  { val buff: build.BuffT = build.newBuff()
    var i: Int = 0
    while (i < length)
    { val newArr = f(i, apply(i));
      build.buffGrowArr(buff, newArr)
      i += 1
    }
    build.buffToSeqLike(buff)
  }

  /** Index with element flatMap. Applies the parameter function to the index and each respective element of this sequence. The function returns a [[Arr]] of
   * elements of type B and the method as a whole flattens and then returns the specialised [[Arr]] of type B. The method has 2 versions / name overloads. The
   * default start for the index is 0 if just the function parameter is passed. The second version name overload takes an [[Int]] for the first parameter list,
   * to set the start value of the index. Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen
   * for example in fold methods' (accumulator, element) => B signature. Ideally this method should be overridden in subclasses. */
  def iFlatMap[ArrB <: Arr[?]](iInit: Int)(f: (Int, A) => ArrB)(using build: BuilderArrFlat[ArrB]): ArrB =
  { val buff: build.BuffT = build.newBuff()
    var count: Int = 0
    while (count < length)
    { val newElems = f(count + iInit, apply(count))
      build.buffGrowArr(buff, newElems)
      count += 1
    }
    build.buffToSeqLike(buff)
  }

  /** Takes a second collection as a parameter and zips the elements of this collection and the operand collection and applies the specialised map function from
   * type A and type B to type C. */
  def zipMap[B, C, ArrC <: Arr[C]](operator: Sequ[B])(f: (A, B) => C)(using ev: BuilderArrMap[C, ArrC]): ArrC =
  { val newLen = length.min(operator.length)
    val res = ev.uninitialised(newLen)
    var count = 0
    while(count < newLen)
    { val newElem = f(apply(count), operator.apply(count))
      ev.indexSet(res, count, newElem)
      count += 1
    }
    res
  }

  /** Takes a second collection and third collections as parameters and zips the elements of this collection and the operand collections and applies the
   * specialised map function from type A and type B and type C to type D. */
  def zipMap2[B, C, D, ArrD <: Arr[D]](operator1: Sequ[B], operator2: Sequ[C])(f: (A, B, C) => D)(using ev: BuilderArrMap[D, ArrD]): ArrD =
  { val newLen = length.min(operator1.length).min(operator2.length)
    val res = ev.uninitialised(newLen)
    var count = 0
    while(count < newLen)
    { val newElem = f(apply(count), operator1.apply(count), operator2.apply(count))
      ev.indexSet(res, count, newElem)
      count += 1
    }
    res
  }

  /** Maps from A to B like normal map,but has an additional accumulator of type C that is discarded once the traversal is completed. Note the function
   * signature follows the foreach based convention of putting the collection element 2nd or last as seen for example in fold methods'
   * (accumulator, element) => B signature. */
  def mapWithAcc[B, ArrB <: Arr[B], C](initC: C)(f: (C, A) => (B, C))(using ev: BuilderArrMap[B, ArrB]): ArrB =
  { val res = ev.uninitialised(length)
    var accC: C = initC
    iForeach({ (i, a) =>
          val (newB, newC) = f(accC, a)
          res.setElemUnsafe(i, newB)
          accC = newC
        })
    res
  }

  /** Map from A => [[Either]][E, B]. Returns a successful [[Arr]] of B as long as the function produces no errors, in which case it returns a [[Left]] of the
   * first error encountered usualy takes a [[BuilderArrMap]]. There is a name overload that explicitly takes a more flexible [[BuilderMap]] as the first
   * parameter list. */
  def mapEither[E <: Throwable, B, ArrB <: Arr[B]](f: A => Either[E, B])(using ev: BuilderArrMap[B, ArrB]): Either[E, ArrB] =
  { val acc = ev.newBuff()
    var count = 0
    var optErr: Option[E] = None
    while (count < length & optErr == None)
      f(apply(count)).fold{ newErr => optErr = Some(newErr) }{ g => ev.buffGrow(acc, g); count += 1 }
    optErr match
    { case Some(err) => Left (err)
      case None => Right (ev.buffToSeqLike(acc))
    }
  }
  
  /** Map from A => [[Either]][E, B]. There is a name overload that usingly takes a narrower [[BuilderArrMap]] as the second parameter list. */
  def mapEither[E <: Throwable, B, BB](ev: BuilderMap[B, BB])(f: A => Either[E, B]): Either[E, BB] =
  { val acc = ev.newBuff()
    var count = 0
    var optErr: Option[E] = None
    while (count < length & optErr == None)
      f(apply(count)).fold{ newErr => optErr = Some(newErr) }{ g => ev.buffGrow(acc, g); count += 1 }
    optErr match
    { case Some(err) => Left(err)
      case None => Right(ev.buffToSeqLike(acc))
    }
  }
  
  /** maps each element to an [[Either]] accumulating successes and errors. */
  def mapErrBiAcc[E <: Throwable, B, BB](f: A => Either[E, B])(using ctE: ClassTag[E], ctB: ClassTag[B]): ErrBiAcc[E, B] =
  { val acc = ErrBiAccBuff[E, B]()
    foreach{a => acc.grow(f(a)) }
    acc.unbuff
  }

  /** flatMaps each element to an [[ErrBiAcc]] accumulating successes and errors. */
  def flatMapErrBiAcc[E <: Throwable, B, BB](f: A => ErrBiAcc[E, B])(using ctE: ClassTag[E], ctB: ClassTag[B]): ErrBiAcc[E, B] =
  { val acc = ErrBiAccBuff[E, B]()
    foreach { a => acc.growAcc(f(a)) }
    acc.unbuff
  }

  /** Maps to an Array. */
  def mapArray[B](f: A => B)(using ct: ClassTag[B]): Array[B] =
  { val res = new Array[B](length)
    var i = 0
    foreach{ a => res(i) = f(a); i += 1 }
    res
  }
  
  /*def mapResults[E, B <: EffectReport, R <: Results[E, B]](f: A => Either[E, B])(using build: ResultsBuilder[E, B, R]) : R ={
    val eithers: RArr[Either[E, B]] = map(f)
    build.fromSequ(eithers)
  }*/
  
  /*def flatMapResults[E, B <: EffectReport, R <: Results[E, B]](f: A => R)(using ctR: ClassTag[R], build: ResultsBuilder[E, B, R]): R = {
    val res1: RArr[R] = map(a => f(a))
    build.compound(res1)
  }*/

  /** Map from A => B, returning an [[Either]] of [[List]]. */
  def mapErrBiList[E <: Throwable, B](f: A => Either[E, B]): Either[E, List[B]] =
  { var count = 0
    var list: List[B] = Nil
    var res: Either[E, List[B]] = Right(list)
    while (count < length & res.isRight)
      f(apply(count)).fold{ e => res = Left(e) }{ a =>
        list = a :: list
        count += 1
      }
    res.map(_.reverse)
  }

  /** map 2 elements of A to 1 element of B. Ignores the last element on a collection of odd numbered length. */
  def map2To1[B, ArrB <: Arr[B]](f: (A, A) => B)(using ev: BuilderArrMap[B, ArrB]): ArrB =
  { val res = ev.uninitialised(length)
    var count = 0
    while (count + 1  < length)
    {  ev.indexSet(res, count, f(apply(count), apply(count + 1)))
      count += 2
    }
    res
  }
  
  def bestOfGet(init: A @uncheckedVariance)(f1: A => Boolean)(f2: (A, A) => Boolean): A =
  { var res = init
    foreach{a => if (f1(a) && f2(res, a)) res = a}
    res
  }

  def filter[ArrA <: Arr[A] @uncheckedVariance](f: A => Boolean)(using ev: BuilderArrMap[A, ArrA] @uncheckedVariance): ArrA =
  { val buff = ev.newBuff()
    foreach{ a => onlyIf(f(a)){ ev.buffGrow(buff, a)}}
    ev.buffToSeqLike(buff)
  }

  def filterNot[ArrA <: Arr[A] @uncheckedVariance](f: A => Boolean)(using ev: BuilderArrMap[A, ArrA] @uncheckedVariance): ArrA =
  { val buff = ev.newBuff()
    foreach{a => onlyIf(!f(a)){ev.buffGrow(buff, a)}}
    ev.buffToSeqLike(buff)
  }

  def filterToList(f: A => Boolean): List[A] =
  { var acc: List[A] = Nil
    foreach{ a => if (f(a)) acc ::= a }
    acc.reverse
  }

  /** Maps over a function from A to any Iterable and flattens the result into an [[RArr]][A]. */
  def flatToIterableMap[B, ArrB <: Arr[B]](f: A => Iterable[B])(using ev: BuilderArrMap[B, ArrB]): ArrB =
  { val buff = ev.newBuff(length)
    foreach(a => ev.buffGrowIter(buff, f(a)))
    ev.buffToSeqLike(buff)
  }

  /** Folds over this sequence starting with the initial value */
  def foldLeft[B](initial: B)(f: (B, A) => B): B =
  { var acc: B = initial
    foreach(a => acc = f(acc, a))
    acc
  }

  def foldLeft[B](f: (B, A) => B)(using ev: DefaultValue[B]): B =
  { var acc: B = ev.default
    foreach(a => acc = f(acc, a))
    acc
  }

  def indexOf(elem: A @uncheckedVariance): Int =
  { var result = -1
    var count  = 0
    while (count < length & result == -1)
    { if (elem == apply(count)) result = count
    else count += 1
    }
    result
  }

  /** Return the index of the first element where predicate is true, or -1 if predicate not true forall. */
  def indexWhere(f: A => Boolean): Int =
  { var count = 0
    var result = -1
    while(count < length & result == -1)
    { if(f(apply(count))) result = count
      count += 1
    }
    result
  }

  /** Foreachs over the tail of this sequence. Performs a side effecting function on each element of this sequence excluding the first. */
  def tailForeach[U](f: A => U): Unit =
  { var count = 1
    while(count < length) { f(apply(count)); count += 1 }
  }

  /** Performs a side effecting function on each element of this sequence excluding the last. The function may return Unit. If it does return a non-Unit value
   * it is discarded. The [U] type parameter is there just to avoid warnings about discarded values and can be ignored by method users. */
  def initForeach[U](f: A => U): Unit =
  { var count = 0
    while(count < length - 1)
    { f(apply(count))
      count += 1
    }
  }

  /** foldLeft over the tail of this sequence. */
  def tailfold[B](initial: B)(f: (B, A) => B): B =
  { var acc: B = initial
    tailForeach(a => acc = f(acc, a))
    acc
  }
  
  /** Makes a [[String]] from the separator and a function from the element to a [[String]]. */
  def mkStr(separator: String)(f: A => String): String =
  { var acc: String = ife(length < 1, "", f(apply(0)))
    tailForeach{ el => acc = acc + separator + f(el) }
    acc
  }

  /** Performs a side effecting function on each element of this sequence in reverse order. The function may return Unit. If it does return a non-Unit value it
   * is discarded. The [U] type parameter is there just to avoid warnings about discarded values and can be ignored by method users. */
  def reverseForeach[U](f: A => U): Unit =
  { var count = length
    while(count > 0) { count -= 1; f(apply(count)) }
  }

  /** Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen for example in fold methods'
   * (accumulator, element) => B signature. */
  def reverseIForeach[U](f: (Int, A) => U): Unit =
  { var count = length
    while(count > 0) { count -= 1; f(count, apply(count)) }
  }

  /** Returns true if the predicate holds true for all values of this sequence, else retruns false. */
  def forAll(p: (A) => Boolean): Boolean =
  { var acc: Boolean = true
    var count = 0
    while (acc & count < length) if (p(apply(count))) count += 1 else acc = false
    acc
  }

  /**  Note the function signature follows the foreach based convention of putting the collection element 2nd or last as seen for example in fold methods'
   * (accumulator, element) => B signature. */
  def iForAll(p: (Int, A) => Boolean): Boolean =
  { var acc: Boolean = true
    var count = 0
    while (acc & count < length) if (p(count, apply(count))) count += 1 else acc = false
    acc
  }

  /** Returns true if this sequence contains a value equal to the parameter value. The passed value for equivalence testing can be a super type of the element
   * type. */
  def contains[A1 >: A](elem: A1): Boolean =
  { var count = 0
    var res = false
    while (res == false & count < length){ if (elem == apply(count)) res = true; count += 1 }
    res
  }

  /** maps this [[Sequ]] to a List */
  def mapList[B <: AnyRef](f: A => B): List[B] =
  { var res: List[B] = Nil
    reverseForeach(res ::= f(_))
    res
  }

  /** Counts the number of elements that fulfil the condition A => Boolean */
  def existsCount(f: A => Boolean): Int =
  { var count = 0
    foreach(el => if (f(el)) count += 1)
    count
  }

  /** Converts this [[Sequ]] to a [[List]]. */
  def toList: List[A] =
  { var acc: List[A] = Nil
    reverseForeach(acc ::= _)
    acc
  }

  def toVector: Vector[A] = toList.toVector

  /** Sums accumulating the results of the A => [[Int]] function. */
  def sumBy(f: A => Int): Int =
  { var acc = 0
    foreach(acc += f(_))
    acc
  }

  /** Sums accumulating the results of the A => [[Double]] function. */
  def sumBy(f: A => Double): Double =
  { var acc: Double = 0
    foreach(acc += f(_))
    acc
  }

  /** Collects values of B by applying partial function to only those elements of A, for which the PartialFunction is defined. */
  def collect[B, BB <: Arr[B]](pf: PartialFunction[A, B])(using ev: BuilderArrMap[B, BB]): BB =
  { val acc = ev.newBuff()
    foreach{a => if (pf.isDefinedAt(a)) ev.buffGrow(acc, pf(a)) }
    ev.buffToSeqLike(acc)
  }

  /** Takes a function from A to [[Either]][?, B]. If the function applied to each element produces a single Good, it is returned else returns [[Left]]. */
  def mapUniqueSucc[B](f: A => Either[Exception, B]): Either[FindException, B] =
  { var count = 0
    var acc: NotFoundEither[B] = NotFoundLeft
    foreach { a => f(a) match
      { case Right(value) =>  { count += 1; acc = Right(value) }
        case _ =>
      }
    }
    ife(count < 2, acc, FailFoundMulti(count))
  }

  /** maps from A to ErrBi[B], collects the successful values. */
  def mapCollectSuccs[B, BB <: Arr[B]](f: A => Either[?, B])(using ev: BuilderArrMap[B, BB]): BB =
  { val acc = ev.newBuff()
    foreach(f(_).foreach(ev.buffGrow(acc, _)))
    ev.buffToSeqLike(acc)
  }

  /** Gives the maximum value of this sequence according to the implicit ordering type class instance, which can be passed explicitly. */
  def max[B >: A](using ord: math.Ordering[B]): A =
  { var acc = apply(0)
    tailForeach{ el => acc = ord.max(acc, el) }
    acc
  }

  /** Gives the minimum value of this sequence according to the implicit ordering type class instance, which can be passed explicitly. */
  def min[B >: A](using ord: math.Ordering[B]): A =
  { var acc = apply(0)
    tailForeach{ el => acc = ord.min(acc, el) }
    acc
  }

  /** Gives the maximum value of type B, produced by applying the function from A to B on each element of this collection, or the default value if the
   * collection is empty. */
  def fMax[B](defaultValue: B)(f: (A) => B)(using cmp: math.Ordering[B]): B = if (empty) defaultValue else
  { var acc = f(head)
    tailForeach{ el => acc = cmp.max(acc, f(el)) }
    acc
  }

  /** Gives the minimum value of type B, produced by applying the function from A to B on each element of this collection, or the default value if the
   *  collection is empty. */
  def fMin[B](defaultValue: B)(f: (A) => B)(using cmp: math.Ordering[B]): B =
  { var acc = f(head)
    tailForeach{ el => acc = cmp.min(acc, f(el)) }
    acc
  }

  /** Applies toString to each element and appends them with given separator. There ia name overload where the first parameter is a function to convert the
   * elements into [[String]]s. */
  def mkStr(separator: String = ""): String = mkStr(_.toString, separator)

  /** Applies the function to convert each element to a [[String]] and then appends them with the separator. There is a name overload which uses toString to
   * replace the first parameter. */
  def mkStr(f: A => String, separator: String): String =
    if (length == 0) ""
    else
    { var acc = f(head)
      var count = 1
      while (count < length)
      { acc += separator + f(apply(count))
        count += 1
      }
      acc
    }

  /** Make a [[String]] using comma-space as separators. */
  def mkStrCommas(fToStr: A => String): String = mkStr(fToStr, ", ")

  /** Make a [[String]] using just commas no spaces as separators. */
  def mkStrJustCommas(fToStr: A => String): String = mkStr(fToStr, ",")

  /** Make a [[String]] using semicolon-space as separators. */
  def mkStrSemis(fToStr: A => String): String = mkStr(fToStr, "; ")

  /** Tries to find te first element of this sequence conforming to the predicate. */
  def find(f: A => Boolean): Option[A] =
  { var count = 0
    var res: Option[A] = None
    while (count < length & res.isEmpty)
    {
      val el = apply(count)
      if (f(el)) res = Some(el)
      else count += 1
    }
    res
  }

  /** Tests if the condition exists for any element of this sequence. */
  def exists(f: A => Boolean): Boolean =
  { var count = 0
    var res = false
    while (count < length & res == false)  if (f(apply(count))) res = true else count += 1
    res
  }

  def partition[ArrA <: Arr[A] @uncheckedVariance](f: A => Boolean)(using build: BuilderArrMap[A, ArrA] @uncheckedVariance): (ArrA, ArrA) =
  { val buff1: build.BuffT = build.newBuff()
    val buff2: build.BuffT = build.newBuff()
    foreach{a => if (f(a)) build.buffGrow(buff1, a) else build.buffGrow(buff2,a) }
    (build.buffToSeqLike(buff1), build.buffToSeqLike(buff2) )
  }

  /** The element String allows the composition of toString for the whole collection. The syntax of the output will be reworked. */
  override def elemsStr: String = map(fElemStr).mkStr("; ").enParenth

  /** Takes a function that returns an [[Either]] and returns the first [[Right]]. */
  def findRight[E <: Throwable, B](f: A => Either[E, B]): Either[ExcNotFound.type, B] =
  { var res: Either[ExcNotFound.type, B] = NotFoundLeft
    var i = 0
    while (i < length && res.isLeft)
    { val bi = f(apply(i))
       bi match
       { case Right(b) => res = Right(b)
         case _ =>
       }
      i += 1
    }
    res
  }

  /** Partitions the code and element's [[String]]s into an alphabetic [[String]] and a natural number. First matches on the alphabetic and then for results
   * that match the same number of letters, it matches on the numbers. */
  def alphaNatMatch(code: String)(f: A => String): A =
  { val (alpha, codeNum) = code.alphaNatPartition
    var res = head
    val (str0, c0) = f(res).alphaNatPartition
    var lessonNum = c0
    var matchNum = alpha.countMatchingChars(str0)
    tailForeach { newA =>
      val (str, newLessonNum) = f(newA).alphaNatPartition
      val newMatchNum = alpha.countMatchingChars(str)
      val good: Boolean = newMatchNum match
      { case nm if nm > matchNum => true
        case nm if nm == matchNum => (newLessonNum - codeNum).abs < (lessonNum - codeNum).abs
        case _ => false
      }
      if (good)
      { res = newA
        matchNum = newMatchNum
        lessonNum = newLessonNum
      }
    }
    res
  }
}

/** Base trait for all specialist Array buffer classes. Note there is no growArr methods on Buff. These methods are placed in the builders inheriting from
 * [[BuilderSeqLike]]. */
trait Buff[A] extends Any, Sequ[A], SeqLikeBacked[A]
{ def grow(newElem: A): Unit
}