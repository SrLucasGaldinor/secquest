type P = { tamanho?: number }

const base = { viewBox: '0 0 24 24', 'aria-hidden': true } as const

export const Escudo = () => (
  <svg width="26" height="26" {...base}>
    <path d="M12 2.8l7.5 2.8v6c0 4.6-3.1 8-7.5 9.6-4.4-1.6-7.5-5-7.5-9.6v-6L12 2.8z" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinejoin="round" />
    <path d="M9.3 10.2l2.6 2.3-2.6 2.3" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    <path d="M13.4 14.9h2.4" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" />
  </svg>
)

export const SetaEsquerda = ({ tamanho = 20 }: P) => (
  <svg width={tamanho} height={tamanho} {...base}>
    <path d="M15 5l-7 7 7 7" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const SetaDireita = ({ tamanho = 16 }: P) => (
  <svg width={tamanho} height={tamanho} {...base}>
    <path d="M9 5l7 7-7 7" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const Check = () => (
  <svg width="16" height="16" {...base}>
    <path d="M5 12.5l4.5 4.5L19 7.5" fill="none" stroke="currentColor" strokeWidth="3.2" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const Lua = () => (
  <svg width="16" height="16" {...base}>
    <path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)

export const Cadeado = () => (
  <svg width="22" height="22" {...base}>
    <rect x="5" y="11" width="14" height="9" rx="2" fill="none" stroke="currentColor" strokeWidth="1.9" />
    <path d="M8 11V8a4 4 0 0 1 8 0v3" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" />
  </svg>
)

export const Play = () => (
  <svg width="14" height="14" {...base}>
    <path d="M7 4.5v15l12-7.5z" fill="currentColor" />
  </svg>
)

export const Fechar = () => (
  <svg width="18" height="18" {...base}>
    <path d="M6 6l12 12M18 6L6 18" fill="none" stroke="currentColor" strokeWidth="2.4" strokeLinecap="round" />
  </svg>
)

export const Concluida = () => (
  <svg width="16" height="16" {...base}>
    <circle cx="12" cy="12" r="9" fill="none" stroke="#3ddc84" strokeWidth="2" />
    <path d="M8 12.5l3 3 5-6" fill="none" stroke="#3ddc84" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
)