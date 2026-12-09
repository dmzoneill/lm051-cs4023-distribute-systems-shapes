import java.awt.Color;
import java.awt.Graphics;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JPanel;

/** Canvas that holds the shapes drawn by the client and the server. */
public final class Drawpanel extends JPanel {
  /** Serialisation id. */
  private static final long serialVersionUID = 1L;

  /** Fewest random shapes. */
  private static final int MIN_SHAPES = 15;

  /** Extra random shapes added to the minimum. */
  private static final int EXTRA_SHAPES = 5;

  /** Largest random x coordinate. */
  private static final int MAX_WIDTH = 750;

  /** Largest random y coordinate. */
  private static final int MAX_HEIGHT = 500;

  /** Exclusive upper bound of a random colour channel. */
  private static final int COLOUR_RANGE = 255;

  /** Line, rectangle and oval. */
  private static final int SHAPE_KINDS = 3;

  /** Kind value for a line. */
  private static final int KIND_LINE = 0;

  /** Kind value for a rectangle. */
  private static final int KIND_RECTANGLE = 1;

  /** Shapes currently on the canvas. */
  private Shape[] shapes = new Shape[0];

  /** Source of random shapes. */
  private Random rand;

  /**
   * Creates a canvas and, when asked, fills it with random shapes.
   *
   * @param draw whether to create random shapes now
   */
  public Drawpanel(final boolean draw) {
    this.init();
    if (draw) {
      this.createRandomShapes();
    }
  }

  /** Replaces the canvas contents with a new set of random shapes. */
  public void createRandomShapes() {
    int count = MIN_SHAPES + this.rand.nextInt(EXTRA_SHAPES);
    Shape[] next = new Shape[count];
    for (int i = 0; i < next.length; i++) {
      next[i] = this.makeRandomShape();
    }
    this.shapes = next;
  }

  /**
   * Shapes currently on the canvas.
   *
   * @return a copy of the shape list
   */
  public Shape[] getShapes() {
    return Arrays.copyOf(this.shapes, this.shapes.length);
  }

  /**
   * Replaces the shapes on the canvas.
   *
   * @param next the shapes to show, or null for none
   */
  public void setShapes(final Shape[] next) {
    if (next == null) {
      this.shapes = new Shape[0];
    } else {
      this.shapes = Arrays.copyOf(next, next.length);
    }
    this.repaint();
  }

  /**
   * Paints every shape.
   *
   * @param g the graphics context
   */
  @Override
  public void paintComponent(final Graphics g) {
    super.paintComponent(g);
    for (Shape shape : this.shapes) {
      shape.draw(g);
    }
  }

  /** White background and a fresh random source. */
  private void init() {
    this.setBackground(Color.WHITE);
    this.rand = new Random();
  }

  /**
   * One random line, rectangle or oval.
   *
   * @return the shape
   */
  private Shape makeRandomShape() {
    int kind = this.rand.nextInt(SHAPE_KINDS);
    int red = this.rand.nextInt(COLOUR_RANGE);
    int green = this.rand.nextInt(COLOUR_RANGE);
    int blue = this.rand.nextInt(COLOUR_RANGE);
    Color color = new Color(red, green, blue);
    int x1 = this.rand.nextInt(MAX_WIDTH);
    int y1 = this.rand.nextInt(MAX_HEIGHT);
    int x2 = this.rand.nextInt(MAX_WIDTH);
    int y2 = this.rand.nextInt(MAX_HEIGHT);
    boolean fill = this.rand.nextBoolean();
    if (kind == KIND_LINE) {
      return new Line(x1, y1, x2, y2, color, fill);
    }
    if (kind == KIND_RECTANGLE) {
      return new Rectangle(x1, y1, x2, y2, color, fill);
    }
    return new Oval(x1, y1, x2, y2, color, fill);
  }
}
