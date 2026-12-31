package in.instello.module.fee;

import static org.assertj.core.api.Assertions.assertThat;

import in.instello.module.fee.entity.FeeCategory;
import in.instello.module.fee.entity.FeeType;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class FeeEntityKeyTest {

  @Test
  void feeCategoryDerivesLowercaseHyphenatedKeyFromName() {
    FeeCategory category = FeeCategory.builder().name("  College   fee ").build();

    ReflectionTestUtils.invokeMethod(category, "deriveKey");

    assertThat(category.getKey()).isEqualTo("college-fee");
  }

  @Test
  void feeTypeDerivesLowercaseHyphenatedKeyFromName() {
    FeeType feeType = FeeType.builder().name(" Annual Tuition ").build();

    ReflectionTestUtils.invokeMethod(feeType, "deriveKey");

    assertThat(feeType.getKey()).isEqualTo("annual-tuition");
  }

  @Test
  void renamingAnEntityRegeneratesItsKey() {
    FeeCategory category = FeeCategory.builder().name("College fee").build();
    FeeType feeType = FeeType.builder().name("Annual Tuition").build();

    ReflectionTestUtils.invokeMethod(category, "deriveKey");
    ReflectionTestUtils.invokeMethod(feeType, "deriveKey");
    category.setName("College Bus");
    feeType.setName("Laboratory Fee");
    ReflectionTestUtils.invokeMethod(category, "deriveKey");
    ReflectionTestUtils.invokeMethod(feeType, "deriveKey");

    assertThat(category.getKey()).isEqualTo("college-bus");
    assertThat(feeType.getKey()).isEqualTo("laboratory-fee");
  }
}
