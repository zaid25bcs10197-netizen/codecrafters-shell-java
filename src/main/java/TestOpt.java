import org.jline.reader.LineReader;
public class TestOpt {
    public static void main(String[] args) {
        for (LineReader.Option opt : LineReader.Option.values()) {
            System.out.println(opt.name());
        }
    }
}
