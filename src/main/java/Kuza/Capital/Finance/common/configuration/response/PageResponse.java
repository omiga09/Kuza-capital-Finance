package Kuza.Capital.Finance.common.configuration.response;
import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        boolean hasNext,
        boolean hasPrevious,
        List<Integer> pageNumbers
) {
    public static <T> PageResponse<T> of(List<T> content, org.springframework.data.domain.Page<?> page) {
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                page.hasNext(),
                page.hasPrevious(),
                java.util.stream.IntStream.range(0, page.getTotalPages())
                        .boxed().toList()
        );
    }
}
