object Search {

  def bySourceId(readings: List[Reading], sourceId: String): List[Reading] =
    readings.filter(_.sourceId == sourceId)
    
  def bySourceType(readings: List[Reading], sourceType: SourceType): List[Reading] =
    readings.filter(_.sourceType == sourceType)
    
  def byCondition(readings: List[Reading], condition: Condition): List[Reading] =
    readings.filter(_.condition == condition)
}
