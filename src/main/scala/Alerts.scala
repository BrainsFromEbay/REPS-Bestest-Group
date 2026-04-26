import java.time.LocalDateTime

object Alerts {
  case class Alert(sourceId: String, severity: String, message: String)
  def checkAlerts(readings: List[Reading]): List[Alert] = {
    val cutoff = LocalDateTime.now().minusHours(24)
    val recent = readings.filter(r => r.timestamp.isAfter(cutoff))
    val conditionAlerts: List[Alert] = readings.filter(x => x.condition == Condition.Broken || x.condition == Condition.Degraded).map(a => Alert(
      a.sourceId,
      a.condition match {
        case Condition.Broken   => "High"
        case Condition.Degraded => "Moderate"
        case _                  => "None"
      },
      a.condition match {
        case Condition.Broken   => "Immediate attention required"
        case Condition.Degraded => "Monitor closely"
        case _                  => ""
      }
    ))
    conditionAlerts
    }
}
