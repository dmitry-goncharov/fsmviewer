package ru.dwerty.fsm.fsmviewer.parser

import ru.dwerty.fsm.fsmviewer.model._

import java.io._
import scala.reflect.runtime
import scala.tools.reflect.ToolBox
import scala.util.Using
import scala.util.chaining.scalaUtilChainingOps

object Parser {
  private val PACKAGE = "package"
  private val PACKAGE_OBJECT = "package object"
  private val IMPORT = "import"
  private val WHEN = "when("
  private val CASE = "case "
  private val TRANSITION = "goto"

  def parse(file: File): List[Node] = {
    file
      .pipe(getString)
      .pipe(getNodes)
  }

  private def getString(file: File): String = {
    Using.resource(new BufferedReader(new InputStreamReader(new FileInputStream(file)))) { reader =>
      LazyList
        .continually(reader.readLine())
        .takeWhile(_ != null)
        .map(_.trim)
        .filter(_.nonEmpty)
        .filterNot(line => line.startsWith(PACKAGE) && !line.startsWith(PACKAGE_OBJECT))
        .filterNot(line => line.startsWith(IMPORT))
        .mkString("\n")
    }
  }

  private def getNodes(src: String): List[Node] = {
    runtime
      .currentMirror
      .mkToolBox()
      .parse(src)
      .filter { tree =>
        val strTree = tree.toString()
        strTree.startsWith(WHEN) && strTree.contains(CASE)
      }
      .map(_.children)
      .flatMap {
        case whenTree :: caseTree :: Nil =>
          Option((whenTree.children.drop(1), caseTree.children))
        case _ => None
      }
      .flatMap { case (whens, cases) => whens
        .map { whenTree =>
          val nodeName = whenTree.toString()
          val elements = cases
            .flatMap { caseTree =>
              caseTree.children match {
                case event :: transition :: Nil => transition.children match {
                  case element :: toNodeName :: Nil =>
                    if (element.toString().equals(TRANSITION)) {
                      Option(Transition(event.toString(), nodeName, toNodeName.toString()))
                    } else {
                      Option(Stop)
                    }
                  case _ => None
                }
                case _ => None
              }
            }
          Node(nodeName, elements)
        }
      }
  }
}