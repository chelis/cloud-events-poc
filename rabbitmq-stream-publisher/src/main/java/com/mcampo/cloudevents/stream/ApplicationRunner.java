package com.mcampo.cloudevents.stream;

import org.springframework.stereotype.Component;
import com.mcampo.cloudevents.stream.Receiver;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Qualifier;

@Component
public class ApplicationRunner implements CommandLineRunner {

  private final Receiver receiver1;
  private final Receiver receiver2;

  public ApplicationRunner(@Qualifier("receiver1") Receiver receiver1, @Qualifier("receiver2") Receiver receiver2) {
    this.receiver1 = receiver1;
    this.receiver2 = receiver2;
    
  }

  @Override
  public void run(String... args) throws Exception {
    System.out.println("receiving messages...");
    receiver1.receive();
    receiver2.receive();
    // while (true) {
      

    //   try {
    //     Thread.sleep(1000);
    //   } catch (InterruptedException e) {
    //     e.printStackTrace();
    //   }
    // }
  }

}
