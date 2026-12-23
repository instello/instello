# Frontend UI

- For UI work, read the project [shadcn skill](../.agents/skills/shadcn/SKILL.md) and the relevant rules it links to.
- Check the target app’s `components.json`. Use Bun and the existing shared shadcn package in `packages/ui`. Import components from `@instello/ui/components/*`.
- Reuse shadcn components, variants, and theme tokens. Use Tailwind for layout and avoid custom styling for controls that shadcn provides.
- For forms, use TanStack Form for validation and follow the [shadcn form rules](../.agents/skills/shadcn/rules/forms.md). Preserve server-side validation.
