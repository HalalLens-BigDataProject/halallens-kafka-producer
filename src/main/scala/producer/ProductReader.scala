
package producer

import scala.io.Source

object ProductReader {

  def readProducts(filePath: String): Iterator[String] = {
    val source = Source.fromFile(filePath, "UTF-8")

    try {
      source.getLines()
        .filter(_.trim.nonEmpty)
        .map(_.trim)
        .toList
        .iterator
    } finally {
      source.close()
    }
  }
}
