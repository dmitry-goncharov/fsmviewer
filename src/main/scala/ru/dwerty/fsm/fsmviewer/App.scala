package ru.dwerty.fsm.fsmviewer

import com.typesafe.scalalogging.LazyLogging
import ru.dwerty.fsm.fsmviewer.model._
import ru.dwerty.fsm.fsmviewer.listener.AwtMouseListener
import ru.dwerty.fsm.fsmviewer.parser.Parser
import org.graphstream.graph.implementations.MultiGraph

import java.io.File

object App extends LazyLogging {
  System.setProperty("org.graphstream.ui", "swing")

  def main(args: Array[String]): Unit = {
    val file = getFile(args)
    val nodes = getNodes(file)

    val graph = new MultiGraph(file.getAbsolutePath)
    graph.setAttribute("ui.quality")
    graph.setAttribute("ui.antialias")
    graph.setAttribute("ui.default.title", file.getAbsolutePath)
    graph.setAutoCreate(true)
    graph.setStrict(false)

    nodes
      .map { node =>
        graph.addNode(node.name).setAttribute("ui.label", node.name)
        node
      }
      .flatMap(_.elements)
      .foreach {
        case Transition(name, fromNodeName, toNodeName) =>
          val edgeId = s"$fromNodeName-$name-$toNodeName"
          graph.addEdge(edgeId, fromNodeName, toNodeName, true).setAttribute("ui.label", name)
        case Stop =>
      }

    val view = graph.display.getDefaultView
    val listener = AwtMouseListener(view)
    view.addListener(AwtMouseListener.CLICK_DESCRIPTOR, listener)
    view.addListener(AwtMouseListener.MOTION_DESCRIPTOR, listener)
  }

  private def getFile(args: Array[String]): File = {
    if (args.isEmpty) {
      logger.info("Usage: java -jar <path-to-fsmviewer-jar-file> <path-to-fsm-source-scala-file>")
      System.exit(1)
    }
    new File(args(0))
  }

  private def getNodes(file: File): List[Node] = {
    try {
      Parser.parse(file)
    } catch {
      case t: Throwable =>
        logger.error(s"Error on parse file: ${file.getAbsolutePath}", t)
        System.exit(1)
        Nil
    }
  }
}
		