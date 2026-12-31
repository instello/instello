<template>
  <Layout body-class="bg-slate-100">
    <Preheader>Your admission application form is ready.</Preheader>

    <Container class="max-w-md mx-auto px-4 py-10">
      <Section class="rounded-2xl bg-white px-8 py-10">
        <Img
          th:src="${logoUrl}"
          src="https://instello.in/instello.svg"
          width="160"
          alt="Instello"
          class="mx-auto"
        />

        <Text class="m-0 mt-8 text-xs font-semibold uppercase tracking-widest text-indigo-600">
          Admission application
        </Text>
        <Heading class="mt-2 text-2xl font-semibold text-slate-900">
          Complete your application
        </Heading>
        <Text class="m-0 mt-4 text-sm text-slate-600">
          Your application is for
          <Text as="span" class="font-semibold text-slate-900" th:text="${institutionName}">Institution</Text>
          and
          <Text as="span" class="font-semibold text-slate-900" th:text="${programName}">Program</Text>
          (<Text as="span" th:text="${academicYear}">2026</Text>).
        </Text>

        <Section class="mt-6 rounded-lg bg-slate-50 px-5 py-4">
          <Text class="m-0 text-sm text-slate-600">
            Entry type:
            <Text as="span" class="font-semibold text-slate-900" th:text="${entryType}">Regular</Text>
          </Text>
          <Text class="m-0 mt-2 text-sm text-slate-600">
            Admission category:
            <Text as="span" class="font-semibold text-slate-900" th:text="${admissionCategory}">KCET</Text>
          </Text>
          <Text class="m-0 mt-2 text-sm text-slate-600">
            Caste category:
            <Text as="span" class="font-semibold text-slate-900" th:text="${casteCategory}">OBC</Text>
          </Text>
        </Section>

        <Section class="mt-8 text-center">
          <Button
            th:href="${formUrl}"
            href="http://localhost:3000/admissions/application-form"
            class="rounded-lg bg-indigo-600 px-6 py-3 text-sm font-semibold text-white"
          >
            Open application form
          </Button>
        </Section>

        <Text class="m-0 mt-6 text-sm text-slate-500">
          This link expires at
          <Text as="span" class="font-semibold text-slate-900" th:text="${expiresAt}">date and time</Text>.
        </Text>
        <Text class="m-0 mt-6 text-xs text-slate-500">
          Institution and admission selections are fixed for this application link.
        </Text>
      </Section>

      <Text class="m-0 mt-6 text-center text-xs text-slate-400">
        Instello · contact@instello.in
      </Text>
    </Container>
  </Layout>
</template>
