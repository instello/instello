package in.instello.utils;

public final class ColumnTransformers {

  private ColumnTransformers() {}

  public static final String NORMALIZE = "NULLIF(TRIM(LOWER(?)), '')";

  public static final String TRIM_TO_NULL = "NULLIF(TRIM(?), '')";

  public static final String LOWERCASE = "LOWER(?)";

  public static final String TRIM = "TRIM(?)";
}
