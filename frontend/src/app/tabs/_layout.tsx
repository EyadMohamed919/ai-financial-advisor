import { Tabs } from 'expo-router';
import { StyleSheet, View } from 'react-native';
import { BlurView } from 'expo-blur';
import { Ionicons } from '@expo/vector-icons';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';

export default function TabLayout() {
  return (
    <Tabs
      screenOptions={{
        headerShown: false,

        // 1. Float the bar and give it a translucent glass border
        tabBarStyle: {
          position: 'absolute',
          bottom: 24,
          left: 20,
          right: 20,
          height: 60,
          borderRadius: 24,
          marginLeft:10,
          marginRight:10,
          backgroundColor: 'rgba(0, 0, 0, 0.2)', // Subtle frosted tint
          borderTopWidth: 1,
          borderWidth: 1,
          borderColor: 'rgba(255, 255, 255, 0.25)', // Crisp glass edge
          elevation: 0,
          overflow: 'hidden', // Clips the BlurView to the rounded corners
          paddingBottom: 8,
          paddingTop: 2,
        },

        // 2. Render the native blur behind the tabs
        tabBarBackground: () => (
          <BlurView
            tint="dark"
            intensity={45}
            style={StyleSheet.absoluteFill}
          />
        ),

        tabBarItemStyle: {
          borderRadius: 16,
          marginHorizontal: 6,
        },

        // 3. Active and inactive tint colors
        tabBarActiveTintColor: '#ffffff',
        tabBarInactiveTintColor: 'rgba(255, 255, 255, 0.6)',
        tabBarLabelStyle: {
          fontSize: 10,

          fontWeight: '600',
        },
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: 'Chat',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'chatbubble-ellipses' : 'chatbubble-ellipses-outline'}
              size={size}
              color={color}
            />
          ),
        }}
      />

      <Tabs.Screen
        name="dashboard"
        options={{
          title: 'Dashboard',
          tabBarIcon: ({ color, size, focused }) => (
            <MaterialIcons
              name={focused ? 'analytics' : 'analytics'}
              size={size}
              color={color}
            />
          ),
        }}
      />

      <Tabs.Screen
        name="profile"
        options={{
          title: 'Profile',
          tabBarIcon: ({ color, size, focused }) => (
            <Ionicons
              name={focused ? 'person' : 'person-outline'}
              size={size}
              color={color}
            />
          ),
        }}
      />

      
    </Tabs>

  );
}
