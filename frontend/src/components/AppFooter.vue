<template>
  <footer class="footer">
    <a href="/" class="logo">
      <img src="@/assets/logo.svg" alt="VerbaFix" class="logo-img" />
      <span class="logo-text">erba<span class="accent">Fix</span></span>
    </a>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: auto;
  background: var(--color-bg);
  border-top: 1px solid var(--color-border);
  text-align: center;
  padding: 1.2rem;
}
.logo {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  font-size: 1.3rem;
  font-weight: 700;
  text-decoration: none;
  max-width: 1200px;
  margin: 0 auto;
}

.logo-text { color: var(--color-text); }
</style>
