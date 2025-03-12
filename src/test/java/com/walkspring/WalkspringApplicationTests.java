import com.walkspring.WalkspringApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = WalkspringApplication.class)  // ✅ Hauptklasse explizit setzen
class WalkspringApplicationTests {

	@Test
	void contextLoads() {
	}
}
