package sokolov.spring.intertechtest.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import sokolov.spring.intertechtest.model.OrderedResult;
import sokolov.spring.intertechtest.model.UnorderedResult;

@Component
public class ResultFormatter {

    public String formatOrdered(OrderedResult result) {
        return "" + result.toCsvString() + "\n\n";
    }

    public String formatUnordered(UnorderedResult result) {
        return "" + result.toCsvString() + "\n\n";
    }

    public MediaType getMediaType() {
        return MediaType.TEXT_EVENT_STREAM;
    }
}
