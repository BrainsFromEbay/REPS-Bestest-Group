object Alerts {
  case class Alert(sourceId: String, severity: String, message: String)
  
  private def capacity(t: SourceType): Double = t match {
    case SourceType.Solar => 100.0
    case SourceType.Wind  => 80.0
    case SourceType.Hydro => 120.0
  }

  // Threshold for low output alert
  private val LowOutputRatio = 0.3

  def checkAlerts(readings: List[Reading]): List[Alert] = {
    val latestPerSource = readings.groupBy(_.sourceId).map { case (_, rs) => rs.maxBy(_.timestamp) }
      .toList

    val conditionAlerts = latestPerSource.filter(r => r.condition == Condition.Broken || r.condition == Condition.Degraded)
      .map(a => Alert(
        a.sourceId,
        a.condition match {
          case Condition.Broken => "High"
          case Condition.Degraded => "Moderate"
          case _ => "None"
        },
        a.condition match {
          case Condition.Broken => "Immediate attention required"
          case Condition.Degraded => "Monitor closely"
          case _ => ""
        }
      ))
    val outputAlerts = latestPerSource
      .filter(r =>
        r.condition != Condition.Broken &&
        r.sourceType != SourceType.Solar &&
        r.output < capacity(r.sourceType) * LowOutputRatio
      )
      .map(r => Alert(r.sourceId, "Moderate", f"Low output: ${r.output}%.2f kWh"))

    conditionAlerts ++ outputAlerts //return
  }
}
