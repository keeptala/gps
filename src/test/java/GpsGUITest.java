import nz.sodium.StreamSink;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GpsGUITest {
    @Test
    public void testStreamAttachment() {
        StreamSink<GpsEvent> sink = new StreamSink<>();
        GpsGUI gui = new GpsGUI();
        assertDoesNotThrow(() -> gui.attachStream(sink));
    }
}
