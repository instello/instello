package in.instello.annotations.resolvers;

import in.instello.annotations.SanitizePageable;
import in.instello.common.pagination.PageableSanitizer;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@RequiredArgsConstructor
public class SanitizePageableArgumentResolver implements HandlerMethodArgumentResolver {

  private final PageableHandlerMethodArgumentResolver delegate;

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return delegate.supportsParameter(parameter)
        && parameter.hasParameterAnnotation(SanitizePageable.class);
  }

  @Override
  public Pageable resolveArgument(
      MethodParameter parameter,
      @Nullable ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      @Nullable WebDataBinderFactory binderFactory) {

    SanitizePageable config =
        Objects.requireNonNull(parameter.getParameterAnnotation(SanitizePageable.class));
    Pageable pageable =
        delegate.resolveArgument(parameter, mavContainer, webRequest, binderFactory);
    return PageableSanitizer.sanitize(pageable, config.value());
  }
}
