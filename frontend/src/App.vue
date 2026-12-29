<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand"><div class="brand-mark">C</div><div><strong>CloudChainPay</strong><span>MERCHANT</span></div></div>
      <div class="nav-label">WORKSPACE</div>
      <a class="nav-item active"><span class="nav-icon">▦</span> Overview</a>
      <a class="nav-item muted"><span class="nav-icon">◫</span> Payments <small>Coming next</small></a>
      <a class="nav-item muted"><span class="nav-icon">◇</span> API keys <small>Coming next</small></a>
      <a class="nav-item muted"><span class="nav-icon">◎</span> Business profile <small>Coming next</small></a>
      <div class="sidebar-bottom"><div class="avatar">M</div><div><strong>Merchant workspace</strong><span>Portal preview</span></div></div>
    </aside>
    <main class="main"><router-view /></main>
  </div>
</template>
