import java.time.{LocalDate, LocalDateTime}

@main def testAnalysis(): Unit = {

  val readings = List(
    Reading(
      "SL01",
      SourceType.Solar,
      LocalDateTime.of(2026, 4, 28, 10, 0),
      Condition.Operational,
      100.0
    ),
    Reading(
      "SL01",
      SourceType.Solar,
      LocalDateTime.of(2026, 4, 28, 11, 0),
      Condition.Operational,
      200.0
    ),
    Reading(
      "WT01",
      SourceType.Wind,
      LocalDateTime.of(2026, 4, 28, 10, 0),
      Condition.Degraded,
      100.0
    ),
    Reading(
      "HP01",
      SourceType.Hydro,
      LocalDateTime.of(2026, 4, 27, 9, 0),
      Condition.Broken,
      300.0
    )
  )

  println("=== ANALYSIS ===")
  println(Analysis.mean(readings))
  println(Analysis.median(readings))
  println(Analysis.mode(readings))
  println(Analysis.range(readings))
  println(Analysis.midrange(readings))

  println("\n=== FILTER ===")
  println(Filter.hourly(
    readings,
    LocalDateTime.of(2026, 4, 28, 10, 0)
  ))

  println(Filter.daily(
    readings,
    LocalDate.of(2026, 4, 28)
  ))

  println(Filter.weekly(
    readings,
    LocalDate.of(2026, 4, 27)
  ))

  println(Filter.monthly(
    readings,
    2026,
    4
  ))

  println("\n=== SEARCH ===")
  println(Search.bySourceId(readings, "SL01"))

  println("\n=== SORT ===")
  println(Sort.byOutput(readings))
}