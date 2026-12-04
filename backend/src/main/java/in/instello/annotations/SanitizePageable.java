package in.instello.annotations;

import in.instello.common.pagination.SortProfile;
import java.lang.annotation.*;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SanitizePageable {

  SortProfile value();
}
