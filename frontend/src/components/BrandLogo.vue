
<template>
  <div class="brand-mark">
    <svg viewBox="0 0 100 100">
      <defs>
        <linearGradient id="brandGradient"
          x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#42B9FF" />
          <stop offset="100%" stop-color="#934BFA" />
        </linearGradient>
      </defs>

      <rect
        x="3" y="3" width="94" height="94"
        rx="25" fill="url(#brandGradient)"
      />

      <path
        d="M14 65 L40 31 L54 49 L67 27 L88 65 Z"
        fill="white"
      />

      <path
        d="M15 72 Q35 58 51 71 T86 68"
        stroke="white"
        stroke-width="5"
        fill="none"
        stroke-linecap="round"
      />

      <path
        d="M28 80 Q48 66 63 80 T85 79"
        stroke="#B9F3FF"
        stroke-width="3"
        fill="none"
        stroke-linecap="round"
      />

      <path
        d="M76 15 L80 24 L89 28 L80 32 L76 41 L72 32 L63 28 L72 24 Z"
        fill="#FFE58A"
      />
    </svg>
  </div>
</template>

<style scoped>
.brand-mark {
  width: 40px;
  height: 40px;
  flex-shrink: 0;
}

.brand-mark svg {
  width: 100%;
  height: 100%;
  display: block;
}
</style>
