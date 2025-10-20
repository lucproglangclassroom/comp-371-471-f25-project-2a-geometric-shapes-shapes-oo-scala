package edu.luc.cs.laufer.cs371.shapes

// TODO: implement this behavior

import Shape.*

object boundingBox:
  def apply(s: Shape): Location = s match
    case Rectangle(w, h) =>
      Location(0, 0, Rectangle(w, h))

    case Ellipse(rx, ry) =>
      // centered at (0,0), so top-left (-rx, -ry)
      Location(-rx, -ry, Rectangle(rx * 2, ry * 2))

    case Location(x, y, inner) =>
      val Location(ix, iy, Rectangle(iw, ih)) = apply(inner): @unchecked
      Location(x + ix, y + iy, Rectangle(iw, ih))

    case Group(children @ _*) if children.isEmpty =>
      Location(0, 0, Rectangle(0, 0))

    case Group(children @ _*) =>
      val boxes = children.map(apply)
      val quads = boxes.collect { case Location(x, y, Rectangle(w, h)) => (x, y, w, h) }

      val (minX, minY, maxX, maxY) =
        quads.foldLeft((Int.MaxValue, Int.MaxValue, Int.MinValue, Int.MinValue)) {
          case ((minx, miny, maxx2, maxy2), (x, y, w, h)) =>
            (Math.min(minx, x), Math.min(miny, y), Math.max(maxx2, x + w), Math.max(maxy2, y + h))
        }

      Location(minX, minY, Rectangle(maxX - minX, maxY - minY))
  end apply

end boundingBox