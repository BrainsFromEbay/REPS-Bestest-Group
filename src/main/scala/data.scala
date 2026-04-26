import java.time.LocalDateTime

enum Condition:
  case Operational, Degraded, Broken

enum SourceType:
  case Solar, Wind, Hydro

sealed trait EnergySource {
  def id: String
  def condition: Condition
}
case class SolarPanel(id: String, condition: Condition) extends EnergySource

case class WindTurbine(id: String, condition: Condition) extends EnergySource

case class HydroPlant(id: String, condition: Condition) extends EnergySource

case class Reading(
                    sourceId: String,
                    sourceType: SourceType,
                    timestamp: LocalDateTime,
                    condition: Condition,
                    output: Double
                  )
