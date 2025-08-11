package ru.dwerty.fsm.fsmviewer.listener

import org.graphstream.ui.graphicGraph.GraphicElement
import org.graphstream.ui.view.View
import org.graphstream.ui.view.util.InteractiveElement

import java.awt.event._
import java.util

class AwtMouseListener(view: View) extends MouseListener with MouseMotionListener {
  private val sx = 0.9d
  private val elements = util.EnumSet.of(InteractiveElement.NODE, InteractiveElement.EDGE)

  private var element: Option[GraphicElement] = None
  private var px: Int = 0
  private var py: Int = 0

  override def mouseClicked(e: MouseEvent): Unit = {
    val viewPercent = view.getCamera.getViewPercent
    val newViewPercent = e.getButton match {
      case MouseEvent.BUTTON1 => viewPercent * sx
      case MouseEvent.BUTTON3 => viewPercent / sx
      case _ => viewPercent
    }
    view.getCamera.setViewPercent(newViewPercent)
  }

  override def mousePressed(e: MouseEvent): Unit = {
    element = Option(view.findGraphicElementAt(elements, e.getX, e.getY))
    px = e.getX
    py = e.getY
  }

  override def mouseReleased(e: MouseEvent): Unit = {}

  override def mouseEntered(e: MouseEvent): Unit = {}

  override def mouseExited(e: MouseEvent): Unit = {}

  override def mouseDragged(e: MouseEvent): Unit = {
    if (element.isEmpty) {
      val dx = (e.getX - px) / view.getCamera.getMetrics.ratioPx2Gu
      val dy = (e.getY - py) / view.getCamera.getMetrics.ratioPx2Gu
      val p = view.getCamera.getViewCenter
      view.getCamera.setViewCenter(p.x - dx, p.y + dy, p.z)
      px = e.getX
      py = e.getY
    }
  }

  override def mouseMoved(e: MouseEvent): Unit = {}
}

object AwtMouseListener {
  val CLICK_DESCRIPTOR = "Mouse"
  val MOTION_DESCRIPTOR = "MouseMotion"

  def apply(view: View): AwtMouseListener = new AwtMouseListener(view)
}
	
	