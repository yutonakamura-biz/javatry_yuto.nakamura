/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

// #1on1: $最近なんですけど、複数タスクを同時並行するようになった... (2026/11/20)
// $待ち時間もあるので。でもボールを渡すタイミングが一緒になったり、キャパわからなくて取りすぎ取らなさすぎ。
//
// 一つ意識してるのは、タスクを細かくさらに細分化。
// Aの作業、Bの作業、A待ちになったらBやる、Bも待ちになったらはい帰る？わけにもいかない。
// Aの作業の中で細かくA1, A2, A3って作業が分割できるはず...
// すべてが回答待ちってわけじゃなく、回答と関係ないA3があるかもしれない。
// A1, A2, A3まで全部やって回答待ちにするともったいなくて、
// A1, A2だけやって回答待ちにして、待ってる間はA3をやる。
// (探せば、どのみちやんなきゃいけないことってのがあるはず: 待ち要素に依存しない作業)
//
// キャパわからなくて、も、上記のもう少し細かく作業分割の習慣がついていけば、
// そもそもAの作業のボリュームがわかりやすくなってくる。
// その繰り返しをして、作業の分割力、ボリューム見積もり力を何年も鍛えていく。
// ベテランも間違えるけど、ベテランは誤差の範囲が正確になってくる。
// $分解するぞ
/**
 * @author jflute
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private final int displayPrice; // written on ticket, park guest can watch this
    private boolean alreadyIn; // true means this ticket is unavailable

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(int displayPrice) {
        this.displayPrice = displayPrice;
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    public void doInPark() {
        if (alreadyIn) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
        alreadyIn = true;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public boolean isAlreadyIn() {
        return alreadyIn;
    }
}
