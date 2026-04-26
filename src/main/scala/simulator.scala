import java.io.{File, PrintWriter}
import java.time.LocalDateTime
import scala.io.Source

object Simulator {

  val StateFile = "src/main/scala/state.txt"
  val TickMillis = 1000L

  val InitialState: String =
    "SL01,Solar,Operational,0.5\n" +
      "WT01,Wind,Operational,0.5\n" +
      "HP01,Hydro,Operational,0.5"

  private def parseSourceType(s: String): SourceType = s match {
    case "Solar" => SourceType.Solar
    case "Wind" => SourceType.Wind
    case "Hydro" => SourceType.Hydro
  }
  private def parseCondition(s: String): Condition = s match {
    case "Operational" => Condition.Operational
    case "Degraded" => Condition.Degraded
    case "Broken" => Condition.Broken
  }

  case class SourceState(id: String, sourceType: SourceType, condition: Condition, control: Double)
  private var latest: List[Reading] = List.empty

  def getReadings(): List[Reading] = latest

  def loadState(): List[SourceState] = {
    val file = new File(StateFile)
    if (!file.exists() || file.length() == 0) {
      val pw = new PrintWriter(file)
      pw.write(InitialState)
      pw.close()
    }
    val src = Source.fromFile(StateFile)
    val lines = src.getLines().toList
    src.close()
    lines.map { line =>
      val parts = line.split(",")
      SourceState(parts(0), parseSourceType(parts(1)), parseCondition(parts(2)), parts(3).toDouble)
    }
  }

  def computeOutput(s: SourceState): Double = 100 * (s.control + 0.1)

  def stateToReading(s: SourceState, timestamp: LocalDateTime): Reading = {
    Reading(s.id, s.sourceType, timestamp, s.condition, computeOutput(s))
  }

  def run(): Unit = {
    var simTime = LocalDateTime.now().withNano(0)
    while (true) {
      val state = loadState()
      latest = state.map(s => stateToReading(s, simTime))
      simTime = simTime.plusHours(1)
      Thread.sleep(TickMillis)
    }
  }
}
