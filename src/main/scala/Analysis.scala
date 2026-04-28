object Analysis {

  def mean(readings: List[Reading]): Option[Double] =
    if readings.isEmpty then None
    else Some(readings.map(_.output).sum / readings.length)

  def median(readings: List[Reading]): Option[Double] =
    if readings.isEmpty then None
    else
      val sorted = readings.map(_.output).sorted
      val mid = sorted.length / 2
      if sorted.length % 2 == 0
        then Some((sorted(mid - 1) + sorted(mid)) / 2.0)
      else Some(sorted(mid))

  def mode(readings: List[Reading]): Option[Double] =
    if readings.isEmpty then None
    else {
      val grouped =
        readings
          .map(_.output)
          .groupBy(identity)
          .map((key, values) => (key, values.length))

      Some(grouped.maxBy(_._2)._1)
    }

  def range(readings: List[Reading]): Option[Double] =
    if readings.isEmpty then None
    else {
      val outputs = readings.map(_.output)
      Some(outputs.max - outputs.min)
    }

  def midrange(readings: List[Reading]): Option[Double] =
    if readings.isEmpty then None
    else {
      val outputs = readings.map(_.output)
      Some((outputs.max + outputs.min) / 2.0)
    }
}
