import java.io.{File, PrintWriter}
import java.time.LocalDateTime
import scala.io.Source
import scala.util.Random

object Simulator {

  val StateFile = "src/main/scala/state.txt"
  val TickMillis = 1000L

  val InitialState: String =
    "SL01,Solar,Operational,0.5\n" +
      "WT01,Wind,Operational,0.5\n" +
      "HP01,Hydro,Operational,0.5"
      
  def capacity(sourceType: SourceType): Double = sourceType match {
    case SourceType.Solar => 100.0
    case SourceType.Wind => 80.0
    case SourceType.Hydro => 120.0
  }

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

  // The most recent tick readings. Overwritten every tick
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

  def computeOutput(s: SourceState, hour: Int): Double = {
    // base capacity
    val maxCapacity = capacity(s.sourceType)

    val controlEfficiency = s.sourceType match {
      case SourceType.Solar =>
        val sunPosition = math.max(0, math.sin(math.Pi * (hour - 6) / 12))
        val angleMatch = 1.0 - math.abs(s.control - sunPosition)
        sunPosition * angleMatch  // no sun at night, no output
      case SourceType.Wind =>
        s.control
      case SourceType.Hydro =>
        s.control
    }

    // condition factor
    val conditionFactor = s.condition match {
      case Condition.Operational => 1.0
      case Condition.Degraded    => 0.5
      case Condition.Broken      => 0.0
    }

    // random variance
    val variance = 0.95 + Random.between(0.0, 0.10)

    maxCapacity * controlEfficiency * conditionFactor * variance
  }

  def stateToReading(s: SourceState, timestamp: LocalDateTime): Reading = {
    Reading(s.id, s.sourceType, timestamp, s.condition, computeOutput(s, timestamp.getHour))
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
