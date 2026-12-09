import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.UnknownHostException;

/** Sends shapes to the shapes server over a TCP socket. */
public final class ShapesClient {
  /** TCP port of the shapes server. */
  private static final int PORT = 56000;

  /** Server host. */
  private static final String HOST = "localhost";

  /**
   * Sends the shapes and closes the connection.
   *
   * @param shapes the shapes to send
   */
  public void send(final Shape[] shapes) {
    try (Socket socket = new Socket(HOST, PORT);
        DataOutputStream out = open(socket)) {
      new ShapeWire(out).writeAll(shapes);
    } catch (UnknownHostException ex) {
      System.err.println("You are trying to connect to an unknown host!");
    } catch (IOException ex) {
      ex.printStackTrace();
    }
  }

  /**
   * Buffered output for a connected socket.
   *
   * @param socket the open socket
   * @return the data output
   * @throws IOException if the socket has no output
   */
  private static DataOutputStream open(final Socket socket) throws IOException {
    OutputStream raw = socket.getOutputStream();
    OutputStream buffered = new BufferedOutputStream(raw);
    return new DataOutputStream(buffered);
  }
}
