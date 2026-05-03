import java.io.{File, FileWriter, PrintWriter}
import java.time.LocalDateTime
import scala.io.Source

object IO {

  val DataFile = "src/main/scala/readings.csv"
  private var recording: Boolean = false

  private def recorderLoop(): Unit = {
    while (true){
      if (recording){
        save(Simulator.getReadings())
      }
      Thread.sleep(1000)
    }
  }
  def start(): Unit = {
    val t = new Thread(() => recorderLoop())
    t.setDaemon(true)
    t.start()
  }

  def startRecording(): Unit = recording = true
  def stopRecording(): Unit = recording = false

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

  def save(readings: List[Reading]): Unit = {
    val file = new File(DataFile)

    val writer =
      if (file.exists() && file.length() > 0)
        new PrintWriter(new FileWriter(file, true))
      else {
        val pw = new PrintWriter(file)
        pw.println("sourceId,sourceType,timestamp,condition,output")
        pw
      }

    readings.foreach { r =>
      writer.println(
        f"${r.sourceId},${r.sourceType},${r.timestamp},${r.condition},${r.output}%.2f"
      )
    }

    writer.close()
  }

  def load(): List[Reading] = {
    val file = new File(DataFile)

    if (!file.exists()) List.empty
    else {
      val src = Source.fromFile(file)
      val lines = src.getLines().drop(1).filter(_.trim.nonEmpty).toList
      src.close()

      lines.map { line =>
        val parts = line.split(",")

        Reading(
          sourceId = parts(0),
          sourceType = parseSourceType(parts(1)),
          timestamp = LocalDateTime.parse(parts(2)),
          condition = parseCondition(parts(3)),
          output = parts(4).toDouble
        )
      }
    }
  }

}
