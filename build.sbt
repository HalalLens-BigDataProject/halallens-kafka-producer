
ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.18"

lazy val kafkaVersion = "3.9.1"

lazy val root = (project in file("."))
  .settings(
    name := "halallens-kafka-producer",

    libraryDependencies ++= Seq(
      // Apache Kafka Producer
      "org.apache.kafka" % "kafka-clients" % kafkaVersion ,
      "com.fasterxml.jackson.core" % "jackson-databind" % "2.18.3"
    )
  )
