import java.awt.Color;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Binary records for lines, rectangles and ovals.
 *
 * <p>Each record is a type, four coordinates, RGB and a fill flag.
 *
 * <p>Type 0 ends the list. End of stream between records does too.
 *
 * <p>Unknown types, truncated records and bad coordinates are rejected.
 */
public final class ShapeWire {
  /** End of the shape list. */
  private static final int TAG_END = 0;

  /** A line. */
  private static final int TAG_LINE = 1;

  /** A rectangle. */
  private static final int TAG_RECTANGLE = 2;

  /** An oval. */
  private static final int TAG_OVAL = 3;

  /** Read when the stream closes between shapes. */
  private static final int END_OF_STREAM = -1;

  /** Most shapes accepted on one connection. */
  private static final int MAX_SHAPES = 1000;

  /** Largest absolute coordinate accepted. */
  private static final int MAX_COORD = 100000;

  /** Fill flag for an outline. */
  private static final int FILL_OFF = 0;

  /** Fill flag for a filled shape. */
  private static final int FILL_ON = 1;

  /** Socket output, when this object is writing. */
  private final DataOutputStream output;

  /** Socket input, when this object is reading. */
  private final DataInputStream input;

  /**
   * A writer for one connection.
   *
   * @param destination socket output
   */
  public ShapeWire(final DataOutputStream destination) {
    this.output = destination;
    this.input = null;
  }

  /**
   * A reader for one connection.
   *
   * @param source socket input
   */
  public ShapeWire(final DataInputStream source) {
    this.output = null;
    this.input = source;
  }

  /**
   * Writes every shape, then an end marker.
   *
   * @param shapes the shapes to write
   * @throws IOException if a shape cannot be written
   */
  public void writeAll(final Shape[] shapes) throws IOException {
    if (this.output == null || shapes == null) {
      throw new IOException("Missing shapes");
    }
    if (shapes.length > MAX_SHAPES) {
      throw new IOException("Too many shapes");
    }
    for (Shape shape : shapes) {
      this.writeShape(shape);
    }
    this.output.writeByte(TAG_END);
    this.output.flush();
  }

  /**
   * Reads shapes until the end marker or a clean end of stream.
   *
   * @return the shapes, possibly empty
   * @throws IOException if the stream is invalid or truncated
   */
  public Shape[] readAll() throws IOException {
    if (this.input == null) {
      throw new IOException("Missing input");
    }
    ArrayList<Shape> shapes = new ArrayList<>();
    while (true) {
      int tag = this.readTag();
      if (tag == END_OF_STREAM || tag == TAG_END) {
        break;
      }
      if (shapes.size() >= MAX_SHAPES) {
        throw new IOException("Too many shapes");
      }
      shapes.add(this.readShape(tag));
    }
    return shapes.toArray(new Shape[0]);
  }

  /**
   * Writes one shape.
   *
   * @param shape the shape
   * @throws IOException if the kind is unknown or out of range
   */
  private void writeShape(final Shape shape) throws IOException {
    if (shape == null) {
      throw new IOException("Missing shape");
    }
    if (shape.color == null) {
      throw new IOException("Missing color");
    }
    checkCoord(shape.x1);
    checkCoord(shape.y1);
    checkCoord(shape.x2);
    checkCoord(shape.y2);
    this.output.writeByte(tagOf(shape));
    this.output.writeInt(shape.x1);
    this.output.writeInt(shape.y1);
    this.output.writeInt(shape.x2);
    this.output.writeInt(shape.y2);
    this.output.writeByte(shape.color.getRed());
    this.output.writeByte(shape.color.getGreen());
    this.output.writeByte(shape.color.getBlue());
    int fill = shape.fill ? FILL_ON : FILL_OFF;
    this.output.writeByte(fill);
  }

  /**
   * Reads the body of a shape whose type byte was consumed.
   *
   * @param tag the type byte
   * @return the shape
   * @throws IOException if the record is invalid or truncated
   */
  private Shape readShape(final int tag) throws IOException {
    if (tag != TAG_LINE && tag != TAG_RECTANGLE && tag != TAG_OVAL) {
      throw new IOException("Unknown shape type");
    }
    int x1 = this.readCoord();
    int y1 = this.readCoord();
    int x2 = this.readCoord();
    int y2 = this.readCoord();
    int red = this.readChannel();
    int green = this.readChannel();
    int blue = this.readChannel();
    boolean fill = this.readFill();
    Color color = new Color(red, green, blue);
    if (tag == TAG_LINE) {
      return new Line(x1, y1, x2, y2, color, fill);
    }
    if (tag == TAG_RECTANGLE) {
      return new Rectangle(x1, y1, x2, y2, color, fill);
    }
    if (tag == TAG_OVAL) {
      return new Oval(x1, y1, x2, y2, color, fill);
    }
    throw new IOException("Unknown shape type");
  }

  /**
   * Type byte for a shape.
   *
   * @param shape the shape
   * @return the type byte
   * @throws IOException if the kind is not supported
   */
  private static int tagOf(final Shape shape) throws IOException {
    if (shape instanceof Line) {
      return TAG_LINE;
    }
    if (shape instanceof Rectangle) {
      return TAG_RECTANGLE;
    }
    if (shape instanceof Oval) {
      return TAG_OVAL;
    }
    throw new IOException("Unknown shape type");
  }

  /**
   * Next type byte, or end of stream.
   *
   * @return the type byte, or end of stream
   * @throws IOException if the stream fails
   */
  private int readTag() throws IOException {
    try {
      return this.input.readUnsignedByte();
    } catch (EOFException ex) {
      return END_OF_STREAM;
    }
  }

  /**
   * Reads one coordinate and checks its range.
   *
   * @return the coordinate
   * @throws IOException if the value is truncated or out of range
   */
  private int readCoord() throws IOException {
    int value;
    try {
      value = this.input.readInt();
    } catch (EOFException ex) {
      throw new IOException("Truncated shape", ex);
    }
    checkCoord(value);
    return value;
  }

  /**
   * Rejects a coordinate outside the accepted range.
   *
   * @param value the coordinate
   * @throws IOException if the coordinate is out of range
   */
  private static void checkCoord(final int value) throws IOException {
    if (value < -MAX_COORD || value > MAX_COORD) {
      throw new IOException("Coordinate out of range");
    }
  }

  /**
   * Reads one colour channel.
   *
   * @return a value from 0 to 255
   * @throws IOException if the stream ends inside a shape
   */
  private int readChannel() throws IOException {
    try {
      return this.input.readUnsignedByte();
    } catch (EOFException ex) {
      throw new IOException("Truncated shape", ex);
    }
  }

  /**
   * Reads the fill flag. Only 0 and 1 are accepted.
   *
   * @return whether the shape is filled
   * @throws IOException if the flag is truncated or not 0 or 1
   */
  private boolean readFill() throws IOException {
    int flag;
    try {
      flag = this.input.readUnsignedByte();
    } catch (EOFException ex) {
      throw new IOException("Truncated shape", ex);
    }
    if (flag == FILL_OFF) {
      return false;
    }
    if (flag == FILL_ON) {
      return true;
    }
    throw new IOException("Invalid fill flag");
  }
}
