import { lockRequest } from "@/lib/application-lock"

export async function verifyWithDevice(operation: "register" | "unlock") {
  if (
    !window.isSecureContext ||
    !window.PublicKeyCredential?.parseCreationOptionsFromJSON ||
    !window.PublicKeyCredential.parseRequestOptionsFromJSON ||
    !PublicKeyCredential.prototype.toJSON
  ) {
    throw new Error("Use a current browser over HTTPS or localhost to access passkeys.")
  }

  const path = operation === "register" ? "webauthn/registration" : "unlock"
  const credential =
    operation === "register"
      ? await navigator.credentials.create({
          publicKey: PublicKeyCredential.parseCreationOptionsFromJSON(
            await lockRequest<PublicKeyCredentialCreationOptionsJSON>(`${path}/options`, "POST"),
          ),
        })
      : await navigator.credentials.get({
          publicKey: PublicKeyCredential.parseRequestOptionsFromJSON(
            await lockRequest<PublicKeyCredentialRequestOptionsJSON>(`${path}/options`, "POST"),
          ),
        })
  if (!(credential instanceof PublicKeyCredential))
    throw new Error("Device verification was cancelled.")
  await lockRequest(`${path}/verify`, "POST", credential.toJSON())
}
