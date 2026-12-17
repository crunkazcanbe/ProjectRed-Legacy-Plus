#!/usr/bin/env python3
"""Mechanical 1.21 NeoForge -> 1.12.2 Forge rewrites for ported ProjectRed sources (run once per copied file)."""
import re, sys

RULES = [
    (r'\bimport net\.minecraft\.nbt\.CompoundTag;', 'import net.minecraft.nbt.NBTTagCompound;'),
    (r'\bimport net\.minecraft\.nbt\.ListTag;', 'import net.minecraft.nbt.NBTTagList;'),
    (r'\bimport net\.minecraft\.nbt\.Tag;\n', ''),
    (r'\bCompoundTag\b', 'NBTTagCompound'),
    (r'\bListTag\b', 'NBTTagList'),
    (r'\bTag\.TAG_COMPOUND\b', '10'),
    (r'\bTag\.TAG_INT\b', '3'),
    (r'\bTag\.TAG_STRING\b', '8'),
    (r'\.putByte\(', '.setByte('),
    (r'\.putShort\(', '.setShort('),
    (r'\.putInt\(', '.setInteger('),
    (r'\.getInt\(', '.getInteger('),
    (r'\.putLong\(', '.setLong('),
    (r'\.putBoolean\(', '.setBoolean('),
    (r'\.putString\(', '.setString('),
    (r'\.putIntArray\(', '.setIntArray('),
    (r'\.putByteArray\(', '.setByteArray('),
    (r'\.getCompound\(', '.getCompoundTag('),
    (r'\.getList\(', '.getTagList('),
    (r'(\b\w*(?:[tT]ag|nbt)\w*)\.put\(', r'\1.setTag('),
    (r'(\b\w*(?:[tT]ag|nbt)\w*)\.contains\(', r'\1.hasKey('),
    (r'\bimport net\.minecraft\.network\.chat\.Component;', 'import com.dogpound.prlegacy.compat.Component;'),
    (r'\bimport net\.minecraft\.ChatFormatting;', 'import net.minecraft.util.text.TextFormatting;'),
    (r'\bChatFormatting\b', 'TextFormatting'),
    (r'\bimport mrtjp\.projectred\.lib\.Size;', 'import com.dogpound.prlegacy.compat.Size;'),
    (r'\bimport mrtjp\.projectred\.core\.Configurator;', 'import com.dogpound.prlegacy.compat.Config;'),
    (r'Configurator\.SERVER\.(\w+)\.get\(\)', r'Config.\1'),
    (r'\bimport net\.neoforged\.api\.distmarker\.Dist;', 'import net.minecraftforge.fml.relauncher.Side;'),
    (r'\bimport net\.neoforged\.api\.distmarker\.OnlyIn;', 'import net.minecraftforge.fml.relauncher.SideOnly;'),
    (r'@OnlyIn\(Dist\.CLIENT\)', '@SideOnly(Side.CLIENT)'),
    (r'\bimport net\.covers1624\.quack\.annotation\.\w+;\n', ''),
    (r'@(MethodsReturnNonnullByDefault|FieldsAreNonnullByDefault)\n', ''),
    (r'\bimport mrtjp\.projectred\.fabrication\.', 'import com.dogpound.prlegacy.fabrication.'),
    (r'\bnet\.minecraft\.world\.item\.ItemStack\b', 'net.minecraft.item.ItemStack'),
    (r'\bnet\.minecraft\.resources\.ResourceLocation\b', 'net.minecraft.util.ResourceLocation'),
]

for path in sys.argv[1:]:
    s = open(path).read()
    o = s
    for a, b in RULES:
        s = re.sub(a, b, s)
    if s != o:
        open(path, 'w').write(s)
