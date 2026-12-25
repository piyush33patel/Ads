// Ant Design theme configuration file
// For a full list of tokens, see: https://ant.design/docs/react/customize-theme
// Use the Ant Design Theme Editor: https://ant.design/theme-editor

// Visual Identity — Color Palette
export const DEEP_BLUE = "#0B1C3F";          // Primary — backgrounds & headers
export const ELECTRIC_AZURE = "#00AACC";     // Accent — actions & key metrics
export const ACCENT_WHITE = "#FFFFFF";
export const CHARCOAL = "#1A1A1A";           // Neutral — text
export const COOL_GRAY = "#F7F8FA";          // Neutral — surfaces
export const GRADIENT_TEAL = "#00D1C2";      // Accent gradient start
export const GRADIENT_BLUE = "#005BB5";      // Accent gradient end

const theme = {
  token: {
    // Brand & Status Colors
    colorPrimary: ELECTRIC_AZURE,
    colorSuccess: '#52c41a', // Success color
    colorWarning: '#faad14', // Warning color
    colorError: '#ff4d4f',   // Error color
    colorInfo: '#1677ff',    // Info color
    colorLink: ELECTRIC_AZURE,

    // Neutral Colors
    colorTextBase: CHARCOAL,
    colorBgLayout: COOL_GRAY,

    // Typography — Primary typeface: Lexend
    fontFamily: "'Lexend', system-ui, sans-serif",
    fontSize: 15,
    fontWeightStrong: 700,

    fontSizeHeading1: 38,
    fontSizeHeading2: 30,
    fontSizeHeading3: 24,
    fontSizeHeading4: 20,
    fontSizeHeading5: 16,

    lineHeightHeading1: 1.25,
    lineHeightHeading2: 1.3,
    lineHeightHeading3: 1.35,
    lineHeightHeading4: 1.4,
    lineHeightHeading5: 1.45,

    // Border & Radius
    borderRadius: 10,
    borderColor: '#e0e0e0',

    // Spacing & Whitespace
    sizeUnit: 4,
    sizeStep: 4,
    padding: 16,
    paddingLG: 24,
    paddingXL: 32,
    margin: 16,
    marginLG: 24,
    marginXL: 32,

    // Shadows
    boxShadow: '0 2px 8px rgba(0, 0, 0, 0.06)',
    boxShadowSecondary: '0 4px 16px rgba(0, 0, 0, 0.08)',
    boxShadowTertiary: '0 1px 4px rgba(0, 0, 0, 0.04)',

    wireframe: false,
  },
  // Component-specific overrides
  components: {
    Button: {
      // Primary → Azure
      colorPrimary: ELECTRIC_AZURE,
      borderRadius: 12,
      fontWeight: 600,
      controlHeight: 30,
      paddingInline: 10,
      // Secondary (default) → Deep Blue
      defaultColor: DEEP_BLUE,
      defaultBorderColor: DEEP_BLUE,
      defaultHoverColor: ELECTRIC_AZURE,
      defaultHoverBorderColor: ELECTRIC_AZURE,
      // Danger/accent
      colorError: '#d72660',
      colorErrorHover: '#b91d47',
    },
    Input: {
      colorText: CHARCOAL,
      borderRadius: 8,
    },
    Header: {
      colorBgElevated: DEEP_BLUE,
      color: ELECTRIC_AZURE,
    },
    Menu: {
      // Sidebar background color
      colorBgElevated: DEEP_BLUE,
      colorItemBg: DEEP_BLUE,
      colorItemText: ACCENT_WHITE,
      colorItemBgSelected: ELECTRIC_AZURE,
      colorItemTextSelected: ACCENT_WHITE,
    },
    Layout: {
      siderBg: DEEP_BLUE,
      headerBg: DEEP_BLUE,
      bodyBg: COOL_GRAY,
    },
    Card: {
      colorBgContainer: COOL_GRAY,
      borderRadius: 12,
      boxShadowTertiary: '0 1px 4px rgba(0, 0, 0, 0.05)',
      paddingLG: 24,
    },
    Typography: {
      fontWeightStrong: 700,
      titleMarginBottom: '0.5em',
    },
    Table: {
      fontWeightStrong: 500,
    },
    Form: {
      labelFontSize: 14,
    },
  },
};

export default theme; 