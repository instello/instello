import type { NextConfig } from "next"

const apiOrigin = (process.env.API_BASE_URL ?? "http://localhost:8080").replace(/\/$/, "")
const nextConfig: NextConfig = {
  devIndicators: false,
  experimental: { agentUpgrade: "security" },
  allowedDevOrigins: ["127.0.0.1"],
  transpilePackages: ["@instello/ui"],
  async rewrites() {
    return ["/v1/auth/csrf-token", "/v1/access-requests"].map((source) => ({
      source,
      destination: apiOrigin + source,
    }))
  },
}

export default nextConfig
