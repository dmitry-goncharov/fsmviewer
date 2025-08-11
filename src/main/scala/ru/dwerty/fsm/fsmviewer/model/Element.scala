package ru.dwerty.fsm.fsmviewer.model

sealed trait Element

case class Transition(name: String, fromNodeName: String, toNodeName: String) extends Element

case object Stop extends Element
