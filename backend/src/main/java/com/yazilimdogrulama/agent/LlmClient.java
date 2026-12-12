package com.yazilimdogrulama.agent;

import java.io.IOException;

/** LLM sağlayıcısı soyutlaması: testlerde sahte (fake) uygulama kullanılır. */
public interface LlmClient {
    String complete(String systemPrompt, String userPrompt) throws IOException, InterruptedException;
}
