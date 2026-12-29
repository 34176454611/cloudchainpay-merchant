<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand"><div class="brand-mark">C</div><div><strong>CloudChainPay</strong><span>MERCHANT</span></div></div>
      <div class="nav-label">WORKSPACE</div>
      <router-link class="nav-item" active-class="active" to="/"><span class="nav-icon">▦</span> Overview</router-link>
      <router-link class="nav-item" active-class="active" to="/payments"><span class="nav-icon">◫</span> Payments</router-link>
      <router-link class="nav-item" active-class="active" to="/receipts"><span class="nav-icon">▤</span> Receipts</router-link>
      <router-link class="nav-item" active-class="active" to="/api-keys"><span class="nav-icon">◇</span> API keys</router-link>
      <router-link class="nav-item" active-class="active" to="/merchant-profile"><span class="nav-icon">◎</span> Merchant profile</router-link>
      <div class="sidebar-bottom"><div class="avatar">M</div><div><strong>Merchant workspace</strong><span>Portal preview</span></div></div>
    </aside>
    <main class="main"><router-view /></main>
  </div>
</template>
