import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;

/** Receives shapes from a client over a socket. */
public final class ShapesServer {
  /** TCP port the server listens on. */
  private static final int PORT = 56000;

  /** Maximum queued incoming connections. */
  private static final int BACKLOG = 10;

  /** Shapes from the last client. */
  private Shape[] shapes = new Shape[0];

  /**
   * Accepts one client and reads shapes until the client finishes.
   *
   * @throws IOException on socket errors or invalid shape data
   */
  public void listen() throws IOException {
    try (ServerSocket listener = new ServerSocket(PORT, BACKLOG);
        Socket connection = listener.accept();
        DataInputStream in = open(connection)) {
      String host = connection.getInetAddress().getHostName();
      System.out.println("Connection received from " + host);
      this.shapes = new ShapeWire(in).readAll();
    }
  }

  /**
   * Buffered input for an accepted socket.
   *
   * @param socket the accepted socket
   * @return the data input
   * @throws IOException if the socket has no input
   */
  private static DataInputStream open(final Socket socket) throws IOException {
    InputStream raw = socket.getInputStream();
    InputStream buffered = new BufferedInputStream(raw);
    return new DataInputStream(buffered);
  }

  /**
   * Shapes received from the client.
   *
   * @return a copy of the received shapes
   */
  public Shape[] getShapes() {
    return Arrays.copyOf(this.shapes, this.shapes.length);
  }
}
