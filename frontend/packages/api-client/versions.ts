export const apiVersions = [
  {
    id: "v1",
    openApiPath: "/api-docs/v1",
  },
] as const

export type ApiVersionId = (typeof apiVersions)[number]["id"]

/** Default client re-exported from the package root. Must be one of `apiVersions`. */
export const latestApiVersion = "v1" satisfies ApiVersionId

export const openapiOrigin = process.env.OPENAPI_ORIGIN ?? "http://localhost:8080"
