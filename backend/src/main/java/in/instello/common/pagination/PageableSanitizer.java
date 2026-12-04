package in.instello.common.pagination;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableSanitizer {

  private PageableSanitizer() {}

  public static Pageable sanitize(Pageable pageable, SortProfile profile) {
    Map<String, String> properties = profile.getProperties();
    List<Sort.Order> orders = new ArrayList<>();
    for (Sort.Order order : pageable.getSort()) {
      String property = properties.get(order.getProperty());
      if (property != null) {
        orders.add(order.withProperty(property));
      }
    }

    Sort sort = (orders.isEmpty() ? profile.getDefaultSort() : Sort.by(orders)).and(Sort.by("id"));

    return pageable.isPaged()
        ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort)
        : Pageable.unpaged(sort);
  }
}
