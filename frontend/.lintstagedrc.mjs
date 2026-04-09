export default {
  "**/*.{js,ts,vue}": (filenames) => {
    const filtered = filenames.filter(
      (file) => ![".lintstagedrc.mjs"].some((config) => file.endsWith(config)),
    );

    if (filtered.length === 0) {
      return [];
    }

    return ["oxlint --fix", "oxfmt"];
  },
  "**/*.{css,html,json,md,yaml,yml}": ["oxfmt"],
  "../backend/**/*.kt": [
    () => "../backend/gradlew --project-dir ../backend ktlintFormat --no-daemon -q",
  ],
};
