import type { NextConfig } from "next"

const apiOrigin = (process.env.API_BASE_URL ?? "http://localhost:8080").replace(/\/$/, "")

const nextConfig: NextConfig = {
  allowedDevOrigins: ["127.0.0.1"],
  transpilePackages: ["@instello/ui", "@instello/api-client", "@instello/auth"],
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
