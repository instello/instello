import type { NextConfig } from "next"

const apiOrigin = (process.env.API_BASE_URL ?? "http://localhost:8080").replace(/\/$/, "")

const nextConfig: NextConfig = {
  env: { NEXT_PUBLIC_API_BASE_URL: "" },
  allowedDevOrigins: ["127.0.0.1"],
  transpilePackages: ["@instello/ui", "@instello/api-client"],
  async rewrites() {
    return [
      {
        source: "/v1/:path*",
        destination: `${apiOrigin}/v1/:path*`,
      },
    ]
  },
}

export default nextConfig
