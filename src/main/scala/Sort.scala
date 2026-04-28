object Sort {

  def byOutput(readings: List[Reading]): List[Reading] =
    readings.sortBy(_.output)
    
  def byTimestamp(readings: List[Reading]): List[Reading] =
    readings.sortBy(_.timestamp)
    
  def bySource(readings: List[Reading]): List[Reading] =
    readings.sortBy(_.sourceId)
}
