/*
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 * + Copyright 2024. NHN Academy Corp. All rights reserved.
 * + * While every precaution has been taken in the preparation of this resource,  assumes no
 * + responsibility for errors or omissions, or for damages resulting from the use of the information
 * + contained herein
 * + No part of this resource may be reproduced, stored in a retrieval system, or transmitted, in any
 * + form or by any means, electronic, mechanical, photocopying, recording, or otherwise, without the
 * + prior written permission.
 * +++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
 */

package com.nhnacademy.http;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.net.Socket;
import java.util.Objects;

@Slf4j
/* TODO#6 Java에서 Thread는 implements Runnable or extends Thread를 이용해서 Thread를 만들 수 있습니다.
*  implements Runnable을 사용하여 구현 합니다.
*/
// Runnable을 구현하면 new Thread(new HttpRequestHandler(client))처럼 Thread에 작업(run)으로 넘길 수 있습니다.
public class HttpRequestHandler implements Runnable {
    private final Socket client;

    private final static String CRLF="\r\n";

    public HttpRequestHandler(Socket client) {
        //TODO#7 생성자를 초기화 합니다., cleint null or socket close 되었다면 적절히 Exception을 발생시킵니다.
        // null이면 NullPointerException, 이미 닫힌 socket이면 사용할 수 없으므로 IllegalArgumentException을 던집니다.
        if (Objects.isNull(client)) {
            throw new NullPointerException("client socket is null");
        }
        if (client.isClosed()) {
            throw new IllegalArgumentException("client socket is closed");
        }
        this.client = client;
    }


    @Override
    public void run() {
        //TODO#8 exercise-simple-http-server-step1을 참고 하여 구현 합니다.
        // try-with-resources로 응답 후 socket과 stream이 자동으로 닫히게 합니다.
        try (Socket socket = client;
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()))) {

            // 1. 요청 읽기: request line + header를 빈 줄(header 끝)이 나올 때까지 읽어서 로그로 남깁니다.
            StringBuilder requestBuilder = new StringBuilder();
            while (true) {
                String line = bufferedReader.readLine();
                requestBuilder.append(line).append(System.lineSeparator());
                log.debug("line:{}", line);
                if (Objects.isNull(line) || line.isEmpty()) {
                    break;
                }
            }
            log.debug("request:{}", requestBuilder);

            // 2. 응답 body 작성
            StringBuilder responseBody = new StringBuilder();
            responseBody.append("<html>");
            responseBody.append("    <body>");
            responseBody.append("        <h1>hello java</h1>");
            responseBody.append("    </body>");
            responseBody.append("</html>");

            // 3. 응답 header 작성: 각 줄은 CRLF로 끝나고, header와 body 사이에는 빈 줄(CRLF)이 하나 들어갑니다.
            //    Content-Length는 문자 수가 아니라 UTF-8 기준 byte 수여야 합니다.
            StringBuilder responseHeader = new StringBuilder();
            responseHeader.append("HTTP/1.0 200 OK").append(CRLF);
            responseHeader.append("Server: HTTP server/0.1").append(CRLF);
            responseHeader.append("Content-type: text/html; charset=UTF-8").append(CRLF);
            responseHeader.append("Connection: close").append(CRLF); // HTTP 규격 값은 "close" ("Closed"는 규격에 없는 값)
            responseHeader.append("Content-Length:").append(responseBody.toString().getBytes("UTF-8").length).append(CRLF);
            responseHeader.append(CRLF);

            // 4. header + body 전송 후 flush 해서 버퍼에 남은 데이터를 클라이언트로 내보냅니다.
            bufferedWriter.write(responseHeader.toString());
            bufferedWriter.write(responseBody.toString());
            bufferedWriter.flush();

            log.debug("header:{}", responseHeader);
            log.debug("body:{}", responseBody);
        } catch (IOException e) {
            log.error("socket error : {}", e.getMessage());
        }
    }
}
