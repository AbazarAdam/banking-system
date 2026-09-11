import { Stack } from 'expo-router';
import { PaperProvider, MD3LightTheme } from 'react-native-paper';
import { AuthProvider } from '../context/AuthContext';
import { colors } from '../constants/theme';

const theme = { ...MD3LightTheme, colors: { ...MD3LightTheme.colors, primary: colors.blue, secondary: colors.teal, background: colors.bg } };
export default function RootLayout() {
  return <PaperProvider theme={theme}><AuthProvider><Stack screenOptions={{ headerShown: false }} /></AuthProvider></PaperProvider>;
}