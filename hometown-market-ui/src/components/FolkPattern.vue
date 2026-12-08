<template>
  <div class="folk-pattern" aria-hidden="true">
    <svg class="flower flower-a" viewBox="0 0 180 180">
      <circle cx="90" cy="90" r="21" />
      <circle cx="90" cy="42" r="22" />
      <circle cx="90" cy="138" r="22" />
      <circle cx="42" cy="90" r="22" />
      <circle cx="138" cy="90" r="22" />
      <circle cx="56" cy="56" r="20" />
      <circle cx="124" cy="56" r="20" />
      <circle cx="56" cy="124" r="20" />
      <circle cx="124" cy="124" r="20" />
      <path d="M10 90c20-16 38-16 58 0-20 16-38 16-58 0zm102 0c20-16 38-16 58 0-20 16-38 16-58 0z" />
    </svg>
    <svg class="fish fish-a" viewBox="0 0 220 110">
      <path d="M20 55c42-54 110-54 168 0-58 54-126 54-168 0z" />
      <path d="M185 55l31-30v60z" />
      <circle cx="61" cy="43" r="8" />
      <path d="M100 18c12-19 30-22 49-11-17 4-29 12-37 25zm15 74c17 5 32 0 45-14-20 2-36-1-49-13z" />
    </svg>
    <svg class="cloud cloud-a" viewBox="0 0 260 100">
      <path d="M10 64c18-28 43-37 74-25 10-31 47-42 70-19 30-16 67-4 76 25 16-6 26 1 30 19H11z" />
      <path d="M35 76h195M58 88h148" fill="none" stroke="currentColor" stroke-width="5" stroke-linecap="round" />
    </svg>
    <div class="blessing">山川风物<br />人间烟火</div>
  </div>
</template>

<style scoped>
.folk-pattern {
  position: absolute;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  color: #171a1c;
  opacity: .07;
  pointer-events: none;
}
svg { position: absolute; fill: currentColor; }
.flower-a { width: 240px; right: -75px; top: 95px; transform: rotate(12deg); }
.fish-a { width: 230px; left: -45px; bottom: 40px; transform: rotate(-8deg); }
.cloud-a { width: 340px; right: 3%; bottom: -12px; opacity: .7; }
.blessing {
  position: absolute;
  top: 45%;
  right: 25px;
  color: #9a7b45;
  font-family: 'STKaiti', 'KaiTi', serif;
  font-size: 13px;
  letter-spacing: .35em;
  line-height: 2;
  opacity: .5;
}
@media (max-width: 700px) {
  .flower-a { width: 170px; right: -75px; }
  .fish-a { width: 160px; }
  .blessing { display: none; }
}
</style>
