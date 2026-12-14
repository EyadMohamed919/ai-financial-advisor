import React, { useState, useEffect, useRef } from 'react';
import { LinearGradient } from 'expo-linear-gradient';
import AntDesign from '@expo/vector-icons/AntDesign';
import Feather from '@expo/vector-icons/Feather';
import {
  View,
  Text,
  TextInput,
  KeyboardAvoidingView,
  Platform,
  StyleSheet,
  Pressable,
  Keyboard,
  FlatList,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { useRouter, useLocalSearchParams } from 'expo-router';

type Message = {
  id: string;
  text: string;
  sender: 'user' | 'ai';
};

export default function ChatScreen() {
  const [barHeight, setBarHeight] = useState(0);
  const [message, setMessage] = useState('');
  const [isKeyboardVisible, setIsKeyboardVisible] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    {
      id: '1',
      text: 'Hi! I am AFA, your AI Financial Advisor. Ask me about your spending, budgets, or savings goals.',
      sender: 'ai',
    },
  ]);

  const router = useRouter();
  const params = useLocalSearchParams<{ initialMessage?: string }>();
  const flatListRef = useRef<FlatList<Message>>(null);

  // Pre-fill or auto-send if an initialMessage was passed from HomeScreen
  useEffect(() => {
    if (params.initialMessage && params.initialMessage.trim().length > 0) {
      const userMsg: Message = {
        id: Date.now().toString(),
        text: params.initialMessage.trim(),
        sender: 'user',
      };
      setMessages((prev) => [...prev, userMsg]);
    }
  }, [params.initialMessage]);

  // Listen for keyboard open/close
  useEffect(() => {
    const showEvent = Platform.OS === 'ios' ? 'keyboardWillShow' : 'keyboardDidShow';
    const hideEvent = Platform.OS === 'ios' ? 'keyboardWillHide' : 'keyboardDidHide';

    const showListener = Keyboard.addListener(showEvent, () => setIsKeyboardVisible(true));
    const hideListener = Keyboard.addListener(hideEvent, () => setIsKeyboardVisible(false));

    return () => {
      showListener.remove();
      hideListener.remove();
    };
  }, []);

  const handleSend = () => {
    const trimmed = message.trim();
    if (!trimmed) return;

    const newUserMessage: Message = {
      id: Date.now().toString(),
      text: trimmed,
      sender: 'user',
    };

    setMessages((prev) => [...prev, newUserMessage]);
    setMessage('');

    // Placeholder AI reply (replace with your Spring Boot /chat API call)
    setTimeout(() => {
      const aiReply: Message = {
        id: (Date.now() + 1).toString(),
        text: `Analyzing: "${trimmed}"...`,
        sender: 'ai',
      };
      setMessages((prev) => [...prev, aiReply]);
    }, 500);
  };

  return (
    <LinearGradient
      colors={['#000000', '#380053']}
      style={styles.gradientBackground}
    >
      <SafeAreaView style={styles.safeArea}>
        <KeyboardAvoidingView
          style={styles.container}
          behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        >
          {/* Top Bar */}
          <View
            style={styles.topBar}
            onLayout={(event) => setBarHeight(event.nativeEvent.layout.height)}
          >
            <Pressable
              onPress={() => (router.canGoBack() ? router.back() : router.replace('/'))}
              style={[
                styles.topBarButton,
                barHeight > 0 && { width: barHeight, height: barHeight },
              ]}
            >
              <AntDesign name="arrow-left" size={24} color="#ffffff" />
            </Pressable>

            <View style={styles.topBarFitBox}>
              <Text style={styles.topBarBigTitle}>AFA</Text>
              <Text style={styles.topBarSmallTitle}>AI Financial Advisor</Text>
            </View>

            <View
              style={[
                styles.topBarButton,
                barHeight > 0 && { width: barHeight, height: barHeight },
                { opacity: 0 },
              ]}
            >
              <AntDesign name="audit" size={24} color="#ffffff" />
            </View>
          </View>

          {/* Chat Messages List */}
          <FlatList
            ref={flatListRef}
            data={messages}
            keyExtractor={(item) => item.id}
            style={styles.chatList}
            contentContainerStyle={styles.chatListContent}
            onContentSizeChange={() => flatListRef.current?.scrollToEnd({ animated: true })}
            renderItem={({ item }) => {
              const isUser = item.sender === 'user';
              return (
                <View
                  style={[
                    styles.messageBubble,
                    isUser ? styles.userBubble : styles.aiBubble,
                  ]}
                >
                  <Text style={styles.messageText}>{item.text}</Text>
                </View>
              );
            }}
          />

          {/* Bottom Input Bar */}
          <View
            style={[
              styles.inputBarWrapper,
              {
                marginBottom: isKeyboardVisible ? 10 : 15,
                backgroundColor: isKeyboardVisible ? 'white' : '#FFFFFF95',
              },
            ]}
          >
            <Pressable style={styles.inputAddIcon}>
              <Feather name="plus" size={18} color="white" />
            </Pressable>

            <TextInput
              style={[
                styles.inputBar,
                { fontWeight: isKeyboardVisible ? 'bold' : '300' },
              ]}
              value={message}
              onChangeText={setMessage}
              placeholder="Ask about your money..."
              placeholderTextColor={isKeyboardVisible ? '#00000050' : '#000000'}
              multiline
              maxLength={500}
            />

            <Pressable style={styles.inputButtonIcon} onPress={handleSend}>
              <Feather name="arrow-right-circle" size={18} color="white" />
            </Pressable>
          </View>
        </KeyboardAvoidingView>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  gradientBackground: {
    flex: 1,
  },
  safeArea: {
    flex: 1,
  },
  container: {
    flex: 1,
    paddingHorizontal: 20,
  },
  topBar: {
    width: '100%',
    marginTop: 20,
    marginBottom: 10,
    justifyContent: 'space-between',
    flexDirection: 'row',
    alignItems: 'center',
  },
  topBarFitBox: {
    alignItems: 'center',
    justifyContent: 'center',
    flexDirection: 'column',
  },
  topBarBigTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#ffffff',
  },
  topBarSmallTitle: {
    fontSize: 14,
    fontWeight: 'bold',
    opacity: 0.6,
    color: '#ffffff',
  },
  topBarButton: {
    backgroundColor: '#ff80ff20',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius: 10,
    borderWidth: 1,
    borderColor: '#ffffff50',
  },

  // Chat Messages
  chatList: {
    flex: 1,
  },
  chatListContent: {
    paddingVertical: 10,
    gap: 10,
  },
  messageBubble: {
    maxWidth: '80%',
    paddingVertical: 10,
    paddingHorizontal: 14,
    borderRadius: 16,
    borderWidth: 1,
  },
  userBubble: {
    alignSelf: 'flex-end',
    backgroundColor: '#a100a1',
    borderColor: '#ffffff50',
    borderBottomRightRadius: 4,
  },
  aiBubble: {
    alignSelf: 'flex-start',
    backgroundColor: '#ffffff25',
    borderColor: '#ffffff40',
    borderBottomLeftRadius: 4,
  },
  messageText: {
    color: '#ffffff',
    fontSize: 13,
    lineHeight: 18,
  },

  // Input Bar
  inputBarWrapper: {
    height: 50,
    width: '100%',
    alignItems: 'center',
    backgroundColor: '#ffffff',
    flexDirection: 'row',
    padding: 5,
    paddingHorizontal: 7,
    borderWidth: 1,
    borderColor: '#ffffff80',
    borderRadius: 30,
  },
  inputBar: {
    flex: 1,
    height: '100%',
    color: '#000000',
    textAlignVertical: 'center',
    fontWeight: '300',
    fontSize: 12,
    paddingVertical: 5,
    paddingLeft: 10,
  },
  inputButtonIcon: {
    height: '90%',
    aspectRatio: 1,
    backgroundColor: '#a100a1',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#ffffff50',
    borderRadius: 20,
  },
  inputAddIcon: {
    height: '90%',
    aspectRatio: 1,
    backgroundColor: '#ef7fef',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#fea6fe',
    borderRadius: 20,
  },
});
