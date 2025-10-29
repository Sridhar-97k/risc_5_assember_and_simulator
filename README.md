RISC-V Disassembler + Cycle Simulator (Java)

A small Java project that reads a text file of 32-bit binary words, disassembles
RV32I instructions, loads data words into a simple memory model, and then runs a
cycle-by-cycle simulation while logging register state.

Outputs:

disassembly.txt — decoded instructions and data with addresses

simulation.txt — per-cycle trace of PC, instruction, and registers

Features

RV32I subset (as implemented in Vsim.java):

R-type: ADD, SUB, AND, OR, XOR, SLL, SRL, SRA, SLT,

I-type: ADDI, ANDI, ORI, XORI, SLTI, , SLLI, SRLI, SRAI

Loads/Stores: LW, SW

Branches: BEQ, BNE, BLT, BGE, BLTU, BGEU

Jumps: JAL, JALR

Upper immediates: LUI, AUIPC

Pseudo/controls: BREAK, HALT

Two’s-complement decoding for signed immediates.

Memory model backed by words parsed after BREAK/HALT.

Register file x0..x31 initialized to 0, enforced write-ignore for x0.

Cycle log prints registers in rows x00, x08, x16, x24.

Note: The simulator updates the Program Counter (PC) by 4 for most
instructions; branches/jumps compute PC from the decoded immediate.
JAL x0, imm is treated as an unconditional jump (no link).
