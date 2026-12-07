package ing.travelnotebook

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class TravelNotebookApplication

fun main(args: Array<String>) {
    runApplication<TravelNotebookApplication>(*args)
}
