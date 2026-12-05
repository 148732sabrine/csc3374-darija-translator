import React, { useState } from 'react';
import { Button, Platform, ScrollView, StyleSheet, Text, TextInput } from 'react-native';

// Basic authentication transports UTF-8 bytes as Base64.
function basic(user, password) {
  const binary = encodeURIComponent(user + ':' + password).replace(/%([0-9A-F]{2})/g, (_, h) => String.fromCharCode(parseInt(h, 16)));
  return 'Basic ' + btoa(binary);
}

export default function App() {
  const host = Platform.OS === 'android' ? '10.0.2.2' : '127.0.0.1';
  const [url, setUrl] = useState('http://' + host + ':8080/api/translate');
  const [user, setUser] = useState('');
  const [password, setPassword] = useState('');
  const [text, setText] = useState('');
  const [result, setResult] = useState('');
  const [busy, setBusy] = useState(false);

  async function translate() {
    setBusy(true);
    setResult('Translating…');
    try {
      const response = await fetch(url.trim(), {
        method: 'POST',
        headers: {'Content-Type': 'application/json', Authorization: basic(user, password)},
        body: JSON.stringify({text})
      });
      if (!response.ok) throw new Error(response.status === 401 ? 'Check your username and password.' : 'HTTP ' + response.status);
      setResult((await response.json()).translation);
    } catch (error) { setResult(error.message); }
    finally { setBusy(false); }
  }

  return <ScrollView contentContainerStyle={s.page} keyboardShouldPersistTaps="handled">
    <Text style={s.title}>Translate to Darija</Text>
    <Text>Service URL</Text><TextInput style={s.input} value={url} onChangeText={setUrl} autoCapitalize="none" autoCorrect={false}/>
    <Text>Username</Text><TextInput style={s.input} value={user} onChangeText={setUser} autoCapitalize="none"/>
    <Text>Password</Text><TextInput style={s.input} value={password} onChangeText={setPassword} secureTextEntry/>
    <Text>Source text</Text><TextInput style={[s.input,s.source]} multiline maxLength={2000} value={text} onChangeText={setText}/>
    <Button title={busy ? 'Translating…' : 'Translate'} disabled={busy || !text.trim() || !user || !password} onPress={translate}/>
    <Text style={s.heading}>Darija</Text><Text selectable style={s.result}>{result}</Text>
  </ScrollView>;
}
const s = StyleSheet.create({
  page:{paddingHorizontal:20,paddingTop:54,paddingBottom:32},title:{fontSize:28,fontWeight:'bold',marginBottom:20,color:'#18483f'},
  input:{borderWidth:1,borderColor:'#819c93',padding:10,marginTop:4,marginBottom:12,borderRadius:5},
  source:{minHeight:90,textAlignVertical:'top'},heading:{fontSize:20,marginTop:22},result:{fontSize:18,marginTop:8}
});
